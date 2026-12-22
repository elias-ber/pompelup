package com.example.pompelup.data

import android.content.SharedPreferences
import com.example.pompelup.model.AuthResponse
import com.example.pompelup.model.LoginRequest
import com.example.pompelup.model.RefreshTokenRequest
import com.example.pompelup.model.RegisterRequest
import com.example.pompelup.model.TokenResponse
import com.example.pompelup.model.User
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import androidx.core.content.edit

// 10.0.2.2 = machine hôte vue depuis l'émulateur Android
const val BACKEND_URL = "http://10.0.2.2:3000/"

class NotAuthenticatedException : Exception("Utilisateur non connecté")

interface AuthService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    // Échange le refresh token contre une nouvelle paire de jetons
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshTokenRequest): TokenResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshTokenRequest)
}

/**
 * Gère la session : connexion, inscription, déconnexion et jetons JWT.
 * Les jetons sont conservés dans preferences pour survivre au redémarrage de l'app.
 * Les autres repositories passent par authorized pour les routes protégées.
 */
class AuthRepository(
    private val preferences: SharedPreferences,
    baseUrl: String = BACKEND_URL
) {

    companion object {
        const val PREFERENCES_NAME = "auth"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }

    private val service = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthService::class.java)

    // Empêche deux rafraîchissements simultanés (le refresh token change à chaque appel)
    private val refreshMutex = Mutex()

    @Volatile
    private var accessToken: String? = preferences.getString(KEY_ACCESS_TOKEN, null)

    @Volatile
    private var refreshToken: String? = preferences.getString(KEY_REFRESH_TOKEN, null)

    val isLoggedIn: Boolean
        get() = refreshToken != null

    suspend fun register(username: String, mail: String, password: String): User {

        val response = service.register(
            RegisterRequest(username, mail, password)
        )

        saveTokens(response.accessToken, response.refreshToken)

        return response.user
    }

    suspend fun login(mail: String, password: String): User {

        val response = service.login(
            LoginRequest(mail, password)
        )

        saveTokens(response.accessToken, response.refreshToken)

        return response.user
    }

    suspend fun logout() {

        val token = refreshToken

        // La session locale est supprimée même si le serveur ne répond pas
        clearSession()

        if (token != null) {
            service.logout(RefreshTokenRequest(token))
        }
    }

    fun clearSession() {

        accessToken = null
        refreshToken = null

        preferences.edit {
            remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
        }
    }

    /**
     * Exécute [block] avec l'en-tête Authorization ("Bearer ...").
     * En cas de 401, les jetons sont rafraîchis puis la requête est rejouée une fois.
     */
    suspend fun <T> authorized(block: suspend (authorization: String) -> T): T {

        val token = accessToken ?: throw NotAuthenticatedException()

        try {
            return block("Bearer $token")
        } catch (e: HttpException) {
            // 401 = jeton d'accès expiré. Les autres erreurs ne se règlent pas en le renouvelant.
            if (e.code() != 401) throw e
        }

        val newToken = refreshTokens(expiredToken = token)

        return block("Bearer $newToken")
    }

    private suspend fun refreshTokens(expiredToken: String): String = refreshMutex.withLock {

        // Un autre appel a déjà rafraîchi les jetons pendant l'attente
        val current = accessToken
        if (current != null && current != expiredToken) {
            return@withLock current
        }

        val token = refreshToken ?: throw NotAuthenticatedException()

        try {

            val response = service.refresh(RefreshTokenRequest(token))

            saveTokens(response.accessToken, response.refreshToken)

            response.accessToken

        } catch (e: HttpException) {

            // Le refresh token est refusé lui aussi : il faut se reconnecter
            if (e.code() == 401) {
                clearSession()
                throw NotAuthenticatedException()
            }

            throw e
        }
    }

    private fun saveTokens(access: String, refresh: String) {

        accessToken = access
        refreshToken = refresh

        preferences.edit {
            putString(KEY_ACCESS_TOKEN, access)
                .putString(KEY_REFRESH_TOKEN, refresh)
        }
    }
}
