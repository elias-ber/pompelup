package com.example.pompelup.data

import com.example.pompelup.model.Like
import com.example.pompelup.model.Review
import com.example.pompelup.model.UpdateUserRequest
import com.example.pompelup.model.User
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Path

// Routes de pompelup-api liées au compte.
// Toutes demandent le jeton d'accès dans l'en-tête Authorization.
interface UserService {

    // Utilisateur correspondant au jeton envoyé
    @GET("users/me")
    suspend fun getMe(
        @Header("Authorization") authorization: String
    ): User

    // Seuls les champs non nuls sont envoyés, donc modifiés
    @PATCH("users/{id}")
    suspend fun updateUser(
        @Header("Authorization") authorization: String,
        @Path("id") userId: String,
        @Body body: UpdateUserRequest
    ): User

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Header("Authorization") authorization: String,
        @Path("id") userId: String
    )

    @GET("users/{id}/likes")
    suspend fun getLikes(
        @Header("Authorization") authorization: String,
        @Path("id") userId: String
    ): List<Like>

    @GET("users/{id}/reviews")
    suspend fun getReviews(
        @Header("Authorization") authorization: String,
        @Path("id") userId: String
    ): List<Review>
}

class UserRepository(
    private val authRepository: AuthRepository,
    baseUrl: String = BACKEND_URL
) {

    private val service = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(UserService::class.java)

    suspend fun getMe(): User = authRepository.authorized {
        service.getMe(it)
    }

    /**
     * Modifier l'e-mail ou le mot de passe ferme toutes les sessions côté serveur :
     * il faut ensuite se reconnecter.
     */
    suspend fun updateUser(userId: String, request: UpdateUserRequest): User =
        authRepository.authorized {
            service.updateUser(it, userId, request)
        }

    suspend fun deleteUser(userId: String) {

        authRepository.authorized {
            service.deleteUser(it, userId)
        }

        authRepository.clearSession()
    }

    // Uniquement pour l'utilisateur connecté (403 sinon)
    suspend fun getLikes(userId: String): List<Like> = authRepository.authorized {
        service.getLikes(it, userId)
    }

    suspend fun getReviews(userId: String): List<Review> = authRepository.authorized {
        service.getReviews(it, userId)
    }
}
