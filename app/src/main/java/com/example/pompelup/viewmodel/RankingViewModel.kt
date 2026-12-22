package com.example.pompelup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RankingUiState(
    val selectedTab: Int = 0,
    val sortByPrice: Boolean = true,
    val selectedFuel: Fuel = Fuel.GAZOLE,
    val stations: List<Station> = emptyList(),
    val distances: Map<Long, Double> = emptyMap(),
    val loading: Boolean = false,
    val error: Boolean = false,
    val locationError: Boolean = false,
    val likedStationIds: Set<Long> = emptySet(),
    val favoritesEnabled: Boolean = false,
    val favoriteError: String? = null
)

/**
 * Le classement affiche les mêmes stations que la carte :
 * il observe donc l'état de la carte au lieu de rappeler l'API.
 */
class RankingViewModel(
    private val mapState: StateFlow<MapUiState>,
    private val backendState: StateFlow<BackendUiState>
) : ViewModel() {

    companion object {

        fun factory(
            mapState: StateFlow<MapUiState>,
            backendState: StateFlow<BackendUiState>
        ) = viewModelFactory {
            initializer {
                RankingViewModel(mapState, backendState)
            }
        }
    }

    private val _uiState = MutableStateFlow(RankingUiState())
    val uiState = _uiState.asStateFlow()

    init {

        // Deux coroutines car collect ne se termine jamais :
        // la seconde ne démarrerait pas si elles se suivaient
        viewModelScope.launch {
            mapState.collect { map ->
                _uiState.update {
                    it.copy(
                        selectedFuel = map.selectedFuel,
                        stations = sortedStations(map, it.sortByPrice),
                        distances = map.distances,
                        loading = map.loading || map.locating,
                        error = map.error,
                        locationError = map.locationError
                    )
                }
            }
        }

        viewModelScope.launch {
            backendState.collect { backend ->
                _uiState.update {
                    it.copy(
                        likedStationIds = backend.likedStationIds,
                        favoritesEnabled = backend.isLoggedIn && !backend.loading,
                        favoriteError = backend.error
                    )
                }
            }
        }
    }

    fun selectTab(tab: Int) {
        _uiState.update {
            it.copy(selectedTab = tab)
        }
    }

    fun sortBy(price: Boolean) {
        _uiState.update {
            it.copy(
                sortByPrice = price,
                stations = sortedStations(mapState.value, price)
            )
        }
    }

    private fun sortedStations(map: MapUiState, byPrice: Boolean): List<Station> =
        if (byPrice) map.rankedStations else map.nearestStations
}
