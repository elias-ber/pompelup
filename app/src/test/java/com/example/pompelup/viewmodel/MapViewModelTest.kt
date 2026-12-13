package com.example.pompelup.viewmodel

import com.example.pompelup.data.RouteApi
import com.example.pompelup.data.StationRepository
import com.example.pompelup.model.Fuel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.maplibre.spatialk.geojson.Position
import java.io.IOException

class MapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<StationRepository>()
    private val routeApi = mockk<RouteApi>()

    private val paris = Position(longitude = 2.35, latitude = 48.85)

    @Test
    fun `les stations sont classées selon le carburant choisi`() {

        val station1 = fakeStation(id = 1, gazole = 1.80, e10 = 1.60)
        val station2 = fakeStation(id = 2, gazole = 1.70, e10 = 1.90)
        coEvery { repository.getNearbyStations(any(), any()) } returns listOf(station1, station2)

        val viewModel = MapViewModel(repository, routeApi)
        viewModel.searchAround(paris)

        // Gazole par défaut : la station 2 est la moins chère
        assertEquals(listOf(station2, station1), viewModel.uiState.value.rankedStations)

        viewModel.selectFuel(Fuel.E10)

        // En E10, c'est la station 1 qui devient la moins chère
        assertEquals(listOf(station1, station2), viewModel.uiState.value.rankedStations)
    }

    @Test
    fun `une erreur réseau est signalée puis effacée après Réessayer`() {

        // Premier appel en échec, deuxième appel réussi
        coEvery { repository.getNearbyStations(any(), any()) } throws
                IOException() andThen listOf(fakeStation(id = 1, gazole = 1.80))

        val viewModel = MapViewModel(repository, routeApi)
        viewModel.searchAround(paris)

        // La requête a échoué : la carte doit afficher l'erreur
        assertTrue(viewModel.uiState.value.error)

        // Le chargement ne doit pas rester bloqué après un échec
        assertFalse(viewModel.uiState.value.loading)

        viewModel.retry()

        // Le nouvel essai a réussi : l'erreur doit disparaître
        assertFalse(viewModel.uiState.value.error)

        // Et la station reçue doit être affichée
        assertEquals(1, viewModel.uiState.value.stations.size)
    }

    @Test
    fun `un itinéraire sans position affiche une erreur`() {

        val viewModel = MapViewModel(repository, routeApi)

        viewModel.loadRoute(fakeStation(id = 1))

        // Sans point de départ, l'itinéraire est impossible
        assertTrue(viewModel.uiState.value.routeError)

        // Le service d'itinéraire ne doit donc pas être appelé
        coVerify(exactly = 0) { routeApi.getRoute(any(), any(), any()) }
    }
}
