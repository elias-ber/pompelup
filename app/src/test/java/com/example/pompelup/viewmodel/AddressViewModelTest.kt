package com.example.pompelup.viewmodel

import com.example.pompelup.data.AddressApi
import com.example.pompelup.model.Address
import com.example.pompelup.model.AddressGeometry
import com.example.pompelup.model.AddressProperties
import com.example.pompelup.model.AddressResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// runTest et advanceUntilIdle avancent le temps virtuel : le delay(350) n'est pas vraiment attendu
@OptIn(ExperimentalCoroutinesApi::class)
class AddressViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = mockk<AddressApi>()

    private val address = Address(
        properties = AddressProperties(label = "10 Rue de Rivoli, Paris"),
        geometry = AddressGeometry(coordinates = listOf(2.35, 48.85))
    )

    @Test
    fun `moins de 3 lettres ne lance aucune recherche`() = runTest {

        val viewModel = AddressViewModel(api)

        viewModel.search("Pa")
        advanceUntilIdle()

        // L'API ne doit jamais être appelée pour un texte trop court
        coVerify(exactly = 0) { api.search(any(), any()) }

        // Aucune recherche en cours : pas d'indicateur de chargement
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `une recherche affiche les suggestions`() = runTest {

        coEvery { api.search("Rivoli", any()) } returns AddressResponse(listOf(address))

        val viewModel = AddressViewModel(api)
        viewModel.search("Rivoli")

        // Les 350 ms ne sont pas écoulées : la recherche est en cours
        assertTrue(viewModel.uiState.value.loading)

        advanceUntilIdle()

        // L'adresse renvoyée par l'API doit être proposée
        assertEquals(listOf(address), viewModel.uiState.value.suggestions)

        // La recherche est terminée
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `une recherche sans résultat est signalée`() = runTest {

        coEvery { api.search(any(), any()) } returns AddressResponse(emptyList())

        val viewModel = AddressViewModel(api)
        viewModel.search("zzzzqqq")
        advanceUntilIdle()

        // Le message "Aucune adresse trouvée" doit s'afficher
        assertTrue(viewModel.uiState.value.noResult)

        // Une liste vide n'est pas une erreur réseau
        assertFalse(viewModel.uiState.value.error)
    }
}
