package com.example.pompelup.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val backendState = MutableStateFlow(BackendUiState())

    @Test
    fun `le formulaire est envoyable quand les deux champs sont remplis`() {

        val viewModel = LoginViewModel(backendState)

        viewModel.updateMail("alex@test.fr")

        // Le mot de passe est encore vide : le bouton doit rester désactivé
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.updatePassword("secret")

        // Les deux champs sont remplis : le bouton doit s'activer
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun `le formulaire est vidé une fois connecté`() {

        val viewModel = LoginViewModel(backendState)
        viewModel.updateMail("alex@test.fr")
        viewModel.updatePassword("secret")

        // On simule une connexion réussie
        backendState.value = BackendUiState(user = fakeUser)

        // L'e-mail ne doit plus être dans le formulaire
        assertEquals("", viewModel.uiState.value.mail)

        // Le mot de passe ne doit pas rester en mémoire
        assertEquals("", viewModel.uiState.value.password)
    }
}
