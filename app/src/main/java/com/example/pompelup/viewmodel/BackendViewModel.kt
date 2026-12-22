package com.example.pompelup.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pompelup.data.AuthRepository
import com.example.pompelup.data.NotAuthenticatedException
import com.example.pompelup.data.StationRepository
import com.example.pompelup.data.UserRepository
import com.example.pompelup.model.BackendError
import com.example.pompelup.model.Review
import com.example.pompelup.model.UpdateUserRequest
import com.example.pompelup.model.User
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class BackendUiState(
    val user: User? = null,
    val likedStationIds: Set<Long> = emptySet(),
    val reviews: List<Review> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
) {
    val isLoggedIn: Boolean
        get() = user != null
}

/**
 * Source unique des données du compte : session, favoris et avis.
 * Login, SignIn, Profile et Ranking observent son état.
 */
class BackendViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val stationRepository: StationRepository
) : ViewModel() {

    companion object {

        fun factory(
            authRepository: AuthRepository,
            userRepository: UserRepository,
            stationRepository: StationRepository
        ) = viewModelFactory {
            initializer {
                BackendViewModel(authRepository, userRepository, stationRepository)
            }
        }
    }

    private val _uiState = MutableStateFlow(BackendUiState())
    val uiState = _uiState.asStateFlow()

    // Session conservée d'un lancement précédent à recharger avec refreshUser().
    // Le rechargement est lancé par l'UI une fois la permission réseau local obtenue.
    val hasSavedSession: Boolean
        get() = authRepository.isLoggedIn

    fun reportError(message: String) {
        _uiState.update {
            it.copy(error = message)
        }
    }

    // Authentification

    fun register(username: String, mail: String, password: String) = launchRequest {
        onLoggedIn(authRepository.register(username, mail, password))
    }

    fun login(mail: String, password: String) = launchRequest {
        onLoggedIn(authRepository.login(mail, password))
    }

    fun logout() {

        viewModelScope.launch {

            try {

                authRepository.logout()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                // La session locale est déjà supprimée
                Log.w("BACKEND", "Déconnexion serveur impossible", e)
            }

            _uiState.value = BackendUiState()
        }
    }

    // Utilisateur

    fun refreshUser() = launchRequest {
        onLoggedIn(userRepository.getMe())
    }

    fun updateUser(
        username: String? = null,
        mail: String? = null,
        password: String? = null,
        currentPassword: String? = null
    ) = launchRequest {

        val user = _uiState.value.user ?: throw NotAuthenticatedException()

        val updated = userRepository.updateUser(
            user.id,
            UpdateUserRequest(username, mail, password, currentPassword)
        )

        // Le serveur ferme toutes les sessions
        if (mail != null || password != null) {
            authRepository.login(
                updated.mail,
                password ?: requireNotNull(currentPassword)
            )
        }

        _uiState.update {
            it.copy(user = updated)
        }
    }

    fun deleteAccount() = launchRequest {

        val user = _uiState.value.user ?: throw NotAuthenticatedException()

        userRepository.deleteUser(user.id)

        _uiState.value = BackendUiState()
    }

    // Likes

    fun isLiked(stationId: Long): Boolean =
        stationId in _uiState.value.likedStationIds

    fun toggleLike(stationId: Long) = launchRequest {

        if (isLiked(stationId)) {

            stationRepository.unlikeStation(stationId)

            _uiState.update {
                it.copy(likedStationIds = it.likedStationIds - stationId)
            }

        } else {

            stationRepository.likeStation(stationId)

            _uiState.update {
                it.copy(likedStationIds = it.likedStationIds + stationId)
            }
        }
    }

    // Avis

    fun reviewFor(stationId: Long): Review? =
        _uiState.value.reviews.firstOrNull { it.stationId == stationId }

    // Crée ou remplace l'avis de l'utilisateur pour cette station
    fun saveReview(stationId: Long, rating: Int, comment: String?) = launchRequest {

        val review = stationRepository.putReview(
            stationId,
            rating,
            comment?.takeIf { it.isNotBlank() }
        )

        replaceReview(review)
    }

    // Modifie seulement la note et/ou le commentaire
    fun updateReview(stationId: Long, rating: Int? = null, comment: String? = null) = launchRequest {

        val review = stationRepository.patchReview(stationId, rating, comment)

        replaceReview(review)
    }

    fun deleteReview(stationId: Long) = launchRequest {

        stationRepository.deleteReview(stationId)

        _uiState.update { state ->
            state.copy(reviews = state.reviews.filter { it.stationId != stationId })
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    private fun replaceReview(review: Review) {
        _uiState.update { state ->
            state.copy(
                reviews = listOf(review) + state.reviews.filter {
                    it.stationId != review.stationId
                }
            )
        }
    }

    // Après une connexion affiche l'utilisateur puis charge ses favoris et ses avis
    private suspend fun onLoggedIn(user: User) {

        _uiState.update {
            it.copy(user = user)
        }

        val likes = userRepository.getLikes(user.id)
        val reviews = userRepository.getReviews(user.id)

        _uiState.update { state ->
            state.copy(
                likedStationIds = likes.map { it.stationId }.toSet(),
                reviews = reviews
            )
        }
    }

    /**
     * Point de passage commun des requêtes : gère loading, error et la session expirée.
     * Chaque action ne fournit que son propre traitement dans [block].
     */
    private fun launchRequest(block: suspend () -> Unit) {

        viewModelScope.launch {

            _uiState.update {
                it.copy(loading = true, error = null)
            }

            try {

                block()

            } catch (e: CancellationException) {

                // Annulation normale pas une erreur on la laisse passer
                throw e

            } catch (e: NotAuthenticatedException) {

                authRepository.clearSession()

                _uiState.value = BackendUiState(
                    error = "Session expirée, veuillez vous reconnecter"
                )

            } catch (e: Exception) {

                Log.e("BACKEND", "Erreur de requête", e)

                _uiState.update {
                    it.copy(error = e.toErrorMessage())
                }

            } finally {

                _uiState.update {
                    it.copy(loading = false)
                }
            }
        }
    }

    private fun Exception.toErrorMessage(): String = when (this) {

        is HttpException -> {

            // Le backend décrit l'erreur en JSON. Si le corps est illisible, on affiche le code HTTP.
            val body = try {
                response()?.errorBody()?.string()?.let {
                    Gson().fromJson(it, BackendError::class.java)
                }
            } catch (e: Exception) {
                null
            }

            val details = body?.details?.joinToString("\n") { it.message }

            details?.takeIf { it.isNotBlank() }
                ?: body?.error
                ?: "Erreur serveur (${code()})"
        }

        is IOException -> "Impossible de joindre le serveur"

        else -> "Erreur inattendue"
    }
}
