package com.example.pompelup.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val connected = BackendUiState(user = fakeUser)
    private val backendState = MutableStateFlow(connected)

    // Remplit le formulaire et simule l'envoi du nouveau mot de passe
    private fun submitPassword(): ProfileViewModel {

        val viewModel = ProfileViewModel(backendState)
        viewModel.updateCurrentPassword("ancien")
        viewModel.updateNewPassword("nouveau")
        viewModel.onPasswordSubmitted()

        backendState.value = connected.copy(loading = true)

        return viewModel
    }

    @Test
    fun `les champs sont vidés quand le mot de passe est modifié`() {

        val viewModel = submitPassword()

        // Le serveur répond sans erreur
        backendState.value = connected

        // Le message "Mot de passe modifié" doit s'afficher
        assertTrue(viewModel.uiState.value.passwordUpdated)

        // Les deux champs doivent être vides
        assertEquals("", viewModel.uiState.value.currentPassword)
        assertEquals("", viewModel.uiState.value.newPassword)
    }

    @Test
    fun `les champs restent remplis en cas d'erreur`() {

        val viewModel = submitPassword()

        // Le serveur refuse la modification
        backendState.value = connected.copy(error = "Mot de passe actuel incorrect")

        // Aucun message de succès ne doit s'afficher
        assertFalse(viewModel.uiState.value.passwordUpdated)

        // L'erreur du serveur doit être visible sur la page
        assertEquals("Mot de passe actuel incorrect", viewModel.uiState.value.error)

        // La saisie est conservée pour que l'utilisateur puisse la corriger
        assertEquals("nouveau", viewModel.uiState.value.newPassword)
    }
}
