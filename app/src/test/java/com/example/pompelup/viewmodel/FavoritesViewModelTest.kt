package com.example.pompelup.viewmodel

import com.example.pompelup.data.StationRepository
import com.example.pompelup.model.Station
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Faux repository : aucune vraie requête n'est envoyée
    private val repository = mockk<StationRepository>()

    @Test
    fun `les favoris sont affichés après le chargement`() {

        val stations = listOf(fakeStation(id = 1))

        // Réponse en attente : on choisit nous-mêmes quand le serveur répond
        val response = CompletableDeferred<List<Station>>()
        coEvery { repository.getStationsByIds(setOf(1L)) } coAnswers { response.await() }

        val viewModel = FavoritesViewModel(repository)
        viewModel.loadFavorites(setOf(1L))

        // Le serveur n'a pas encore répondu : la page doit être en chargement
        assertTrue(viewModel.uiState.value.loading)

        response.complete(stations)

        // Le serveur a répondu : le chargement doit être terminé
        assertFalse(viewModel.uiState.value.loading)

        // Les stations reçues doivent être dans l'état
        assertEquals(stations, viewModel.uiState.value.stations)
    }

    @Test
    fun `une erreur réseau est signalée`() {

        coEvery { repository.getStationsByIds(any()) } throws IOException()

        val viewModel = FavoritesViewModel(repository)
        viewModel.loadFavorites(setOf(1L))

        // La requête a échoué : la page doit afficher l'erreur
        assertTrue(viewModel.uiState.value.error)

        // Le chargement ne doit pas rester bloqué après un échec
        assertFalse(viewModel.uiState.value.loading)
    }
}
