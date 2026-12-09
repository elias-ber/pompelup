package com.example.pompelup.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pompelup.data.RouteApi
import com.example.pompelup.data.StationRepository
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Route
import com.example.pompelup.model.Station
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.spatialk.geojson.Position

data class MapUiState(
    val userPosition: Position? = null,
    val searchPosition: Position? = null,
    val stations: List<Station> = emptyList(),
    val selectedFuel: Fuel = Fuel.GAZOLE,
    val selectedStation: Station? = null,
    val rankedStations: List<Station> = emptyList(),
    val cheapestIds: Set<Long> = emptySet(),
    val destination: Station? = null,
    val route: Route? = null,
    val routeLoading: Boolean = false,
    val routeError: Boolean = false,
    val cameraRequest: Int = 0
)

class MapViewModel(
    private val stationRepository: StationRepository
) : ViewModel() {

    companion object {

        fun factory(stationRepository: StationRepository) = viewModelFactory {
            initializer {
                MapViewModel(stationRepository)
            }
        }
    }

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState = _uiState.asStateFlow()

    private var stationsJob: Job? = null
    private var routeJob: Job? = null

    fun updateUserPosition(position: Position) {

        _uiState.value = _uiState.value.copy(
            userPosition = position
        )

        searchAround(position)
    }

    fun searchAround(position: Position) {

        clearRoute()

        _uiState.value = _uiState.value.copy(
            searchPosition = position,
            selectedStation = null,
            cameraRequest = _uiState.value.cameraRequest + 1
        )

        loadStations(position)
    }

    private fun loadStations(position: Position) {

        stationsJob?.cancel()

        _uiState.value = _uiState.value.copy(
            stations = emptyList()
        )

        updateRanking()

        stationsJob = viewModelScope.launch {

            try {

                val stations = stationRepository.getNearbyStations(
                    position = position,
                    radiusKm = 5
                )

                _uiState.value = _uiState.value.copy(
                    stations = stations
                )

                updateRanking()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("STATIONS", "Erreur de récupération", e)
            }
        }
    }

    fun selectFuel(fuel: Fuel) {

        _uiState.value = _uiState.value.copy(
            selectedFuel = fuel
        )

        updateRanking()
    }

    private fun updateRanking() {

        val state = _uiState.value

        val rankedStations = state.stations
            .filter {
                it.geom != null &&
                        state.selectedFuel.getPrice(it) != null
            }
            .sortedBy {
                state.selectedFuel.getPrice(it)
            }

        val cheapestIds = rankedStations
            .take((rankedStations.size + 2) / 3)
            .map { it.id }
            .toSet()

        _uiState.value = state.copy(
            rankedStations = rankedStations,
            cheapestIds = cheapestIds
        )
    }

    fun selectStation(station: Station?) {

        _uiState.value = _uiState.value.copy(
            selectedStation = station
        )
    }

    fun loadRoute(station: Station) {

        val start = _uiState.value.searchPosition ?: return
        val end = station.geom ?: return

        routeJob?.cancel()

        _uiState.value = _uiState.value.copy(
            destination = station,
            selectedStation = null,
            route = null,
            routeLoading = true,
            routeError = false
        )

        routeJob = viewModelScope.launch {

            try {

                val coordinates =
                    "${start.longitude},${start.latitude};" +
                            "${end.lon},${end.lat}"

                val response = RouteApi.instance.getRoute(
                    coordinates
                )

                val route = response.routes.firstOrNull()

                if (response.code == "Ok" && route != null) {

                    _uiState.value = _uiState.value.copy(
                        route = route,
                        routeLoading = false
                    )

                } else {

                    _uiState.value = _uiState.value.copy(
                        routeLoading = false,
                        routeError = true
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("ROUTE", "Erreur de calcul", e)

                _uiState.value = _uiState.value.copy(
                    routeLoading = false,
                    routeError = true
                )
            }
        }
    }

    fun clearRoute() {

        routeJob?.cancel()

        _uiState.value = _uiState.value.copy(
            destination = null,
            route = null,
            routeLoading = false,
            routeError = false
        )
    }
}