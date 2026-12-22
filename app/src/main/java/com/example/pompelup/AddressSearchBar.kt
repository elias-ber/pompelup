package com.example.pompelup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pompelup.model.Address
import com.example.pompelup.viewmodel.AddressViewModel
import org.maplibre.spatialk.geojson.Position
import com.example.pompelup.ui.theme.DividerGray
import com.example.pompelup.ui.theme.ErrorOrange
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.TextPrimary
import com.example.pompelup.ui.theme.TextSecondary

@Composable
fun AddressSearchBar(
    onAddressSelected: (Position) -> Unit,
    modifier: Modifier = Modifier,
    addressViewModel: AddressViewModel = viewModel()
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
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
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
                                .padding(14.dp),
                            color = TextPrimary
                        )

                        HorizontalDivider(
                            color = DividerGray
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        if (state.error || state.noResult) {

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White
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
                        ErrorOrange
                    else
                        TextSecondary
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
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
                            color = PrimaryBlue,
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
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = PrimaryBlue
                )
            )
        }
    }
}