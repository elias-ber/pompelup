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
    val error: Boolean = false
)

class AddressViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddressUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun search(query: String) {

        searchJob?.cancel()

        _uiState.value = AddressUiState(
            query = query
        )

        if (query.length < 3) return

        searchJob = viewModelScope.launch {

            delay(350)

            try {

                val suggestions = AddressApi.instance
                    .search(query)
                    .features

                _uiState.value = _uiState.value.copy(
                    suggestions = suggestions
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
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