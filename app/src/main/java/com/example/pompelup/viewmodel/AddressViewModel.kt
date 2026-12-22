package com.example.pompelup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pompelup.data.AddressApi
import com.example.pompelup.model.Address
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddressUiState(
    val query: String = "",
    val suggestions: List<Address> = emptyList(),
    val loading: Boolean = false,
    val error: Boolean = false,
    val noResult: Boolean = false
)

/**
 * Recherche d'adresse avec suggestions pendant la saisie.
 * Partagé par la Carte et le Classement : le texte tapé est le même sur les deux pages.
 */
class AddressViewModel(
    private val addressApi: AddressApi = AddressApi.instance
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressUiState())
    val uiState = _uiState.asStateFlow()

    // Recherche en cours gardée pour pouvoir l'annuler
    private var searchJob: Job? = null

    fun search(query: String) {

        // Nouvelle lettre tapée la recherche précédente ne sert plus
        searchJob?.cancel()

        _uiState.value = AddressUiState(
            query = query
        )

        if (query.length < 3) return

        _uiState.value = _uiState.value.copy(
            loading = true
        )

        searchJob = viewModelScope.launch {

            // Attend une pause dans la saisie. Si une lettre est tapée avant 350 ms,
            // ce job est annulé et la requête n'est jamais envoyée.
            delay(350)

            try {

                val suggestions = addressApi
                    .search(query)
                    .features

                _uiState.value = _uiState.value.copy(
                    suggestions = suggestions,
                    loading = false,
                    noResult = suggestions.isEmpty()
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = true
                )
            }
        }
    }

    fun selectAddress(address: Address) {

        searchJob?.cancel()

        _uiState.value = AddressUiState(
            query = address.properties.label
        )
    }

    fun clearSearch() {

        searchJob?.cancel()

        _uiState.value = AddressUiState()
    }
}