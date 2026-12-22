package com.example.pompelup.viewmodel

import android.location.Location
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
    val nearestStations: List<Station> = emptyList(),
    val distances: Map<Long, Double> = emptyMap(),
    val cheapestIds: Set<Long> = emptySet(),
    val loading: Boolean = false,
    val error: Boolean = false,
    val locating: Boolean = false,
    val locationError: Boolean = false,
    val destination: Station? = null,
    val route: Route? = null,
    val routeLoading: Boolean = false,
    val routeError: Boolean = false,
    // Compteur : il change à chaque recherche pour recentrer la carte
    val cameraRequest: Int = 0
) {
    // Recherche terminée sans erreur mais aucune station trouvée
    val isEmpty: Boolean
        get() = searchPosition != null &&
                stations.isEmpty() &&
                !loading &&
                !error
}

/**
 * Gère la carte : position, stations autour, carburant choisi et itinéraire.
 * RankingViewModel observe son état pour afficher les mêmes stations.
 */
class MapViewModel(
    private val stationRepository: StationRepository,
    private val routeApi: RouteApi = RouteApi.instance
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

    // Requêtes en cours gardées pour les annuler si une nouvelle démarre
    private var stationsJob: Job? = null
    private var routeJob: Job? = null

    fun onLocationRequested() {

        _uiState.value = _uiState.value.copy(
            locating = true,
            locationError = false
        )
    }

    fun onLocationError() {

        _uiState.value = _uiState.value.copy(
            locating = false,
            locationError = true
        )
    }

    fun updateUserPosition(position: Position) {

        _uiState.value = _uiState.value.copy(
            userPosition = position,
            locating = false
        )

        searchAround(position)
    }

    fun searchAround(position: Position) {

        clearRoute()

        _uiState.value = _uiState.value.copy(
            searchPosition = position,
            locationError = false,
            selectedStation = null,
            cameraRequest = _uiState.value.cameraRequest + 1
        )

        loadStations(position)
    }

    fun retry() {
        _uiState.value.searchPosition?.let { loadStations(it) }
    }

    private fun loadStations(position: Position) {

        // Évite qu'une ancienne réponse plus lente remplace la nouvelle
        stationsJob?.cancel()

        _uiState.value = _uiState.value.copy(
            stations = emptyList(),
            distances = emptyMap(),
            loading = true,
            error = false
        )

        // Vide aussi les classements pendant le chargement
        updateRanking()

        stationsJob = viewModelScope.launch {

            try {

                val stations = stationRepository.getNearbyStations(
                    position = position,
                    radiusKm = 5
                )

                // Distance de chaque station rangée par identifiant
                val distances = stations.associate { station ->
                    station.id to calculateDistance(position, station)
                }

                _uiState.value = _uiState.value.copy(
                    stations = stations,
                    distances = distances,
                    loading = false
                )

                updateRanking()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("STATIONS", "Erreur de récupération", e)

                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = true
                )
            }
        }
    }

    private fun calculateDistance(
        position: Position,
        station: Station
    ): Double {

        val geom = station.geom ?: return Double.POSITIVE_INFINITY

        // distanceBetween écrit la distance à vol d'oiseau en mètres dans result[0]
        val result = FloatArray(1)

        Location.distanceBetween(
            position.latitude,
            position.longitude,
            geom.lat,
            geom.lon,
            result
        )

        return result[0] / 1000.0
    }

    fun selectFuel(fuel: Fuel) {

        _uiState.value = _uiState.value.copy(
            selectedFuel = fuel
        )

        updateRanking()
    }

    // Appelée quand les stations ou le carburant changent sans nouvelle requête.
    private fun updateRanking() {

        val state = _uiState.value

        // Seulement les stations qui vendent ce carburant
        val availableStations = state.stations.filter {
            it.geom != null &&
                    state.selectedFuel.getPrice(it) != null
        }

        // Par prix puis par distance si les prix sont égaux
        val rankedStations = availableStations.sortedWith(
            compareBy<Station> {
                state.selectedFuel.getPrice(it)
            }.thenBy {
                state.distances[it.id] ?: Double.POSITIVE_INFINITY
            }
        )

        // Par distance puis par prix si les distances sont égales
        val nearestStations = availableStations.sortedWith(
            compareBy<Station> {
                state.distances[it.id] ?: Double.POSITIVE_INFINITY
            }.thenBy {
                state.selectedFuel.getPrice(it)
            }
        )

        // Le tiers le moins cher affiché en bleu sur la carte.
        // Le + 2 arrondit au supérieur : 1 station donne 1, 4 stations donnent 2.
        val cheapestIds = rankedStations
            .take((rankedStations.size + 2) / 3)
            .map { it.id }
            .toSet()

        _uiState.value = state.copy(
            rankedStations = rankedStations,
            nearestStations = nearestStations,
            cheapestIds = cheapestIds
        )
    }

    fun selectStation(station: Station?) {

        _uiState.value = _uiState.value.copy(
            selectedStation = station
        )
    }

    fun loadRoute(station: Station) {

        routeJob?.cancel()

        val start = _uiState.value.searchPosition
        val end = station.geom

        // Sans point de départ ou d'arrivée aucun itinéraire n'est possible
        if (start == null || end == null) {

            _uiState.value = _uiState.value.copy(
                destination = station,
                selectedStation = null,
                route = null,
                routeLoading = false,
                routeError = true
            )

            return
        }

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

                val response = routeApi.getRoute(
                    coordinates
                )

                val route = response.routes.firstOrNull()

                // OSRM peut répondre sans trouver d'itinéraire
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