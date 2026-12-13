package com.example.pompelup.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RankingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cheapest = fakeStation(id = 1, gazole = 1.60)
    private val nearest = fakeStation(id = 2, gazole = 1.80)

    @Test
    fun `changer le tri change l'ordre des stations`() {

        val mapState = MutableStateFlow(
            MapUiState(
                rankedStations = listOf(cheapest, nearest),
                nearestStations = listOf(nearest, cheapest)
            )
        )
        val viewModel = RankingViewModel(mapState, MutableStateFlow(BackendUiState()))

        // Par défaut, le tri est par prix : la moins chère est en premier
        assertEquals(listOf(cheapest, nearest), viewModel.uiState.value.stations)

        viewModel.sortBy(price = false)

        // Après le tri par distance, la plus proche passe en premier
        assertEquals(listOf(nearest, cheapest), viewModel.uiState.value.stations)
    }

    @Test
    fun `une erreur de la carte est transmise au classement`() {

        val mapState = MutableStateFlow(MapUiState())
        val viewModel = RankingViewModel(mapState, MutableStateFlow(BackendUiState()))

        mapState.value = MapUiState(error = true)

        // Le classement utilise les stations de la carte : il doit afficher la même erreur
        assertTrue(viewModel.uiState.value.error)
    }
}
