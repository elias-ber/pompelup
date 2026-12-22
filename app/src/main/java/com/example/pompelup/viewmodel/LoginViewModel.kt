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

data class LoginUiState(
    val mail: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null
) {
    val canSubmit: Boolean
        get() = !loading && mail.isNotBlank() && password.isNotBlank()
}

/**
 * Gère les champs du formulaire de connexion.
 * La requête est envoyée par BackendViewModel : on observe son état pour loading et error.
 */
class LoginViewModel(
    private val backendState: StateFlow<BackendUiState>
) : ViewModel() {

    companion object {

        fun factory(backendState: StateFlow<BackendUiState>) = viewModelFactory {
            initializer {
                LoginViewModel(backendState)
            }
        }
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    init {

        viewModelScope.launch {
            backendState.collect { backend ->

                // Une fois connecté le mot de passe ne doit pas rester en mémoire
                if (backend.isLoggedIn) clearForm()

                _uiState.update {
                    it.copy(loading = backend.loading, error = backend.error)
                }
            }
        }
    }

    fun updateMail(mail: String) {
        _uiState.update { it.copy(mail = mail) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun clearForm() {
        _uiState.update { it.copy(mail = "", password = "") }
    }
}
