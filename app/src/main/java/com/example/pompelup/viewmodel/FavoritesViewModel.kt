package com.example.pompelup.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pompelup.data.StationRepository
import com.example.pompelup.model.Station
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val stations: List<Station> = emptyList(),
    val loading: Boolean = false,
    val error: Boolean = false
)

/**
 * Charge le détail (adresse, prix) des stations favorites.
 * Les identifiants viennent de BackendViewModel et sont transmis par FavoritesScreen.
 */
class FavoritesViewModel(
    private val stationRepository: StationRepository
) : ViewModel() {

    companion object {

        fun factory(stationRepository: StationRepository) =
            viewModelFactory {
                initializer {
                    FavoritesViewModel(stationRepository)
                }
            }
    }

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState = _uiState.asStateFlow()

    // Chargement en cours annulé si la liste des favoris change entre-temps
    private var favoritesJob: Job? = null

    fun loadFavorites(stationIds: Set<Long>) {

        favoritesJob?.cancel()

        _uiState.value = FavoritesUiState()

        if (stationIds.isEmpty()) return

        favoritesJob = viewModelScope.launch {

            _uiState.value = FavoritesUiState(
                loading = true
            )

            try {

                val stations = stationRepository
                    .getStationsByIds(stationIds)

                _uiState.value = FavoritesUiState(
                    stations = stations
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("FAVORITES", "Erreur de récupération", e)

                _uiState.value = FavoritesUiState(
                    error = true
                )
            }
        }
    }
}