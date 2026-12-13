package com.example.pompelup.viewmodel

import com.example.pompelup.data.AuthRepository
import com.example.pompelup.data.StationRepository
import com.example.pompelup.data.UserRepository
import com.example.pompelup.model.Like
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class BackendViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = mockk<AuthRepository>()
    private val userRepository = mockk<UserRepository>()

    // relaxUnitFun : les fonctions sans valeur de retour (likeStation...) ne font rien
    private val stationRepository = mockk<StationRepository>(relaxUnitFun = true)

    private val viewModel = BackendViewModel(
        authRepository,
        userRepository,
        stationRepository
    )

    // Prépare un serveur qui accepte la connexion, avec la station 1 en favori
    private fun loginSuccessfully() {

        coEvery { authRepository.login(any(), any()) } returns fakeUser
        coEvery { userRepository.getLikes(fakeUser.id) } returns listOf(
            Like(userId = fakeUser.id, stationId = 1, createdAt = "")
        )
        coEvery { userRepository.getReviews(fakeUser.id) } returns emptyList()

        viewModel.login("alex@test.fr", "secret")
    }

    @Test
    fun `une connexion réussie charge l'utilisateur et ses favoris`() {

        loginSuccessfully()

        // L'utilisateur renvoyé par le serveur doit être dans l'état
        assertEquals(fakeUser, viewModel.uiState.value.user)

        // Ses favoris doivent être chargés juste après la connexion
        assertEquals(setOf(1L), viewModel.uiState.value.likedStationIds)

        // La requête est terminée
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `un serveur injoignable affiche un message d'erreur`() {

        coEvery { authRepository.login(any(), any()) } throws IOException()

        viewModel.login("alex@test.fr", "secret")

        // L'utilisateur ne doit pas être considéré comme connecté
        assertFalse(viewModel.uiState.value.isLoggedIn)

        // Le message doit être compréhensible par l'utilisateur
        assertEquals("Impossible de joindre le serveur", viewModel.uiState.value.error)

        // Le chargement ne doit pas rester bloqué après un échec
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `toggleLike ajoute puis retire un favori`() {

        loginSuccessfully()

        viewModel.toggleLike(2)

        // La station 2 doit être ajoutée aux favoris
        assertTrue(viewModel.isLiked(2))

        // L'ajout doit aussi être envoyé au serveur, une seule fois
        coVerify(exactly = 1) { stationRepository.likeStation(2) }

        viewModel.toggleLike(2)

        // Un deuxième appui doit retirer la station des favoris
        assertFalse(viewModel.isLiked(2))

        // Le retrait doit aussi être envoyé au serveur
        coVerify(exactly = 1) { stationRepository.unlikeStation(2) }
    }
}
