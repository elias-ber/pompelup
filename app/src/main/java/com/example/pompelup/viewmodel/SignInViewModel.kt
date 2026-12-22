package com.example.pompelup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val username: String = "",
    val mail: String = "",
    val password: String = "",
    val confirmation: String = "",
    val loading: Boolean = false,
    val error: String? = null
) {
    val passwordsMismatch: Boolean
        get() = confirmation.isNotEmpty() && password != confirmation

    val canSubmit: Boolean
        get() = !loading &&
                username.isNotBlank() &&
                mail.isNotBlank() &&
                password.isNotBlank() &&
                password == confirmation
}

/**
 * Gère les champs du formulaire d'inscription et vérifie que les mots de passe sont identiques.
 * La requête est envoyée par BackendViewModel : on observe son état pour loading et error.
 */
class SignInViewModel(
    private val backendState: StateFlow<BackendUiState>
) : ViewModel() {

    companion object {

        fun factory(backendState: StateFlow<BackendUiState>) = viewModelFactory {
            initializer {
                SignInViewModel(backendState)
            }
        }
    }

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState = _uiState.asStateFlow()

    init {

        viewModelScope.launch {
            backendState.collect { backend ->

                // Une fois inscrit, le mot de passe ne doit pas rester en mémoire
                if (backend.isLoggedIn) clearForm()

                _uiState.update {
                    it.copy(loading = backend.loading, error = backend.error)
                }
            }
        }
    }

    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username) }
    }

    fun updateMail(mail: String) {
        _uiState.update { it.copy(mail = mail) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun updateConfirmation(confirmation: String) {
        _uiState.update { it.copy(confirmation = confirmation) }
    }

    fun clearForm() {
        _uiState.update {
            it.copy(username = "", mail = "", password = "", confirmation = "")
        }
    }
}
