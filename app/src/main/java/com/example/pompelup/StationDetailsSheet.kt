package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import com.example.pompelup.viewmodel.BackendViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailsSheet(
    station: Station,
    selectedFuel: Fuel,
    rank: Int?,
    onDismiss: () -> Unit,
    onRouteClick: () -> Unit,
    backendViewModel: BackendViewModel
) {

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    val liked = station.id in backendState.likedStationIds

    val fuelLabel = stringResource(selectedFuel.labelRes)

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {

            Text(
                text = station.adresse ?: stringResource(
                    R.string.map_station_default_name
                ),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "${station.cp.orEmpty()} " +
                        station.ville.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))

            if (rank != null) {

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    Text(
                        text = if (rank == 1) {
                            stringResource(
                                R.string.map_station_best_price,
                                fuelLabel
                            )
                        } else {
                            stringResource(
                                R.string.map_station_rank,
                                rank,
                                fuelLabel
                            )
                        },
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(Modifier.height(12.dp))
            }

            Fuel.entries.chunked(2).forEach { fuels ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    fuels.forEach { fuel ->

                        FuelPriceCard(
                            station = station,
                            fuel = fuel,
                            selected = fuel == selectedFuel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Button(
                    onClick = {
                        backendViewModel.toggleLike(station.id)
                    },
                    enabled = backendState.isLoggedIn &&
                            !backendState.loading,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (liked)
                            MaterialTheme.colorScheme.tertiary
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {

                    Text(
                        text = stringResource(
                            if (liked)
                                R.string.favorites_heart_filled
                            else
                                R.string.favorites_heart_empty
                        ),
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = stringResource(
                            if (liked)
                                R.string.favorites_added
                            else
                                R.string.map_station_favorite
                        )
                    )
                }

                Button(
                    onClick = onRouteClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = MaterialTheme.shapes.large
                ) {

                    Text(stringResource(R.string.map_route))
                }
            }

            if (!backendState.isLoggedIn) {

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        R.string.favorites_login_required
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (backendState.error != null) {

                Spacer(Modifier.height(8.dp))

                Text(
                    text = backendState.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (station.automate24h.equals(
                    "Oui",
                    ignoreCase = true
                )
            ) {

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.map_station_automate),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (!station.services.isNullOrEmpty()) {

                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.map_station_services),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                station.services.forEach { service ->

                    Text(
                        text = service,
                        modifier = Modifier.padding(vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.map_station_source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FuelPriceCard(
    station: Station,
    fuel: Fuel,
    selected: Boolean,
    modifier: Modifier = Modifier
) {

    val price = fuel.getPrice(station)

    val rupture = station.ruptureTemporaire
        ?.split(";")
        ?.any {
            it.trim().equals(fuel.apiName, ignoreCase = true)
        } == true

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = if (selected)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.surfaceVariant
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 14.dp
            ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(fuel.labelRes),
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = when {
                    rupture -> stringResource(
                        R.string.map_station_rupture
                    )

                    price == null -> stringResource(
                        R.string.common_unavailable
                    )

                    else -> stringResource(
                        R.string.fuel_price_format,
                        price
                    )
                },
                style = if (price != null)
                    MaterialTheme.typography.titleMedium
                else
                    MaterialTheme.typography.labelLarge,
                color = when {
                    selected -> MaterialTheme.colorScheme.onPrimary
                    rupture -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}