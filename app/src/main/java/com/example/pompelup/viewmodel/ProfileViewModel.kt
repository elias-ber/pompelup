package com.example.pompelup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pompelup.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val favoritesCount: Int = 0,
    val reviewsCount: Int = 0,
    val username: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val passwordSubmitted: Boolean = false,
    val passwordUpdated: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null
) {
    val usernameChanged: Boolean
        get() = username.trim() != user?.username

    val canSaveUsername: Boolean
        get() = !loading && username.isNotBlank() && usernameChanged

    val canSavePassword: Boolean
        get() = !loading && currentPassword.isNotBlank() && newPassword.isNotBlank()
}

/**
 * Gère les formulaires du profil : nom d'utilisateur, mot de passe et suppression du compte.
 * Les requêtes sont envoyées par BackendViewModel : on observe son état pour connaître le résultat.
 */
class ProfileViewModel(
    private val backendState: StateFlow<BackendUiState>
) : ViewModel() {

    companion object {

        fun factory(backendState: StateFlow<BackendUiState>) = viewModelFactory {
            initializer {
                ProfileViewModel(backendState)
            }
        }
    }

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {

        viewModelScope.launch {
            backendState.collect { backend ->
                onBackendChanged(backend)
            }
        }
    }

    private fun onBackendChanged(backend: BackendUiState) {

        _uiState.update { state ->

            // Autre utilisateur ou déconnexion : on repart d'un formulaire vide
            val form = if (backend.user?.id == state.user?.id) state else ProfileUiState()

            val updated = form.copy(
                user = backend.user,
                favoritesCount = backend.likedStationIds.size,
                reviewsCount = backend.reviews.size,
                // Le champ reprend le nom du serveur seulement quand celui-ci change
                username = if (backend.user?.username == form.user?.username)
                    form.username
                else
                    backend.user?.username.orEmpty(),
                loading = backend.loading,
                error = backend.error
            )

            // Mot de passe envoyé et requête terminée
            val passwordRequestDone = updated.passwordSubmitted && !backend.loading

            when {
                !passwordRequestDone -> updated

                // Échec : les champs restent remplis pour réessayer
                backend.error != null -> updated.copy(passwordSubmitted = false)

                else -> updated.copy(
                    currentPassword = "",
                    newPassword = "",
                    passwordSubmitted = false,
                    passwordUpdated = true
                )
            }
        }
    }

    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username) }
    }

    fun updateCurrentPassword(password: String) {
        _uiState.update {
            it.copy(currentPassword = password, passwordUpdated = false)
        }
    }

    fun updateNewPassword(password: String) {
        _uiState.update {
            it.copy(newPassword = password, passwordUpdated = false)
        }
    }

    // À appeler juste avant d'envoyer le nouveau mot de passe au backend
    fun onPasswordSubmitted() {
        _uiState.update {
            it.copy(passwordSubmitted = true, passwordUpdated = false)
        }
    }

    fun showDeleteDialog(visible: Boolean) {
        _uiState.update { it.copy(showDeleteDialog = visible) }
    }
}
