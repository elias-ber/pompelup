package com.example.pompelup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.Address
import com.example.pompelup.viewmodel.AddressViewModel
import org.maplibre.spatialk.geojson.Position

@Composable
fun AddressSearchBar(
    addressViewModel: AddressViewModel,
    onAddressSelected: (Position) -> Unit,
    modifier: Modifier = Modifier
) {

    val state by addressViewModel.uiState
        .collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current

    fun selectAddress(address: Address) {

        val coordinates = address.geometry.coordinates

        if (coordinates.size < 2) return

        addressViewModel.selectAddress(address)

        focusManager.clearFocus()

        onAddressSelected(
            Position(
                longitude = coordinates[0],
                latitude = coordinates[1]
            )
        )
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        if (state.suggestions.isNotEmpty()) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                shadowElevation = 4.dp
            ) {

                Column {

                    state.suggestions.forEach { address ->

                        Text(
                            text = address.properties.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectAddress(address)
                                }
                                .padding(14.dp)
                        )

                        HorizontalDivider()
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        if (state.error || state.noResult) {

            Surface(
                shape = MaterialTheme.shapes.extraSmall
            ) {

                Text(
                    text = stringResource(
                        if (state.error)
                            R.string.map_search_error
                        else
                            R.string.map_search_empty
                    ),
                    modifier = Modifier.padding(12.dp),
                    color = if (state.error)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            shadowElevation = 6.dp
        ) {

            TextField(
                value = state.query,
                onValueChange = {
                    addressViewModel.search(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        stringResource(
                            R.string.map_search_placeholder
                        )
                    )
                },
                singleLine = true,
                leadingIcon = if (state.loading) {
                    {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else {
                    null
                },
                trailingIcon = {

                    if (state.query.isNotEmpty()) {

                        TextButton(
                            onClick = {
                                addressViewModel.clearSearch()
                            }
                        ) {
                            Text(
                                stringResource(R.string.common_clear)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        state.suggestions.firstOrNull()?.let {
                            selectAddress(it)
                        }
                    }
                ),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }
}