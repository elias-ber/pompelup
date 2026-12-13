package com.example.pompelup.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SignInViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `l'inscription est bloquée tant que les mots de passe sont différents`() {

        val viewModel = SignInViewModel(MutableStateFlow(BackendUiState()))
        viewModel.updateUsername("Alex")
        viewModel.updateMail("alex@test.fr")
        viewModel.updatePassword("secret")
        viewModel.updateConfirmation("autre")

        // Les mots de passe diffèrent : le message d'erreur doit s'afficher
        assertTrue(viewModel.uiState.value.passwordsMismatch)

        // Et le bouton doit rester désactivé, même si tous les champs sont remplis
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.updateConfirmation("secret")

        // Les mots de passe sont identiques : plus de message d'erreur
        assertFalse(viewModel.uiState.value.passwordsMismatch)

        // L'inscription devient possible
        assertTrue(viewModel.uiState.value.canSubmit)
    }
}
