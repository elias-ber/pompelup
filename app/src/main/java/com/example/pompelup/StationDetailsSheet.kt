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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.ui.theme.AccentOrange
import com.example.pompelup.ui.theme.ErrorOrange
import com.example.pompelup.ui.theme.PrimaryBlue
import com.example.pompelup.ui.theme.PrimaryBlueLight
import com.example.pompelup.ui.theme.SurfaceLight
import com.example.pompelup.ui.theme.TextPrimary
import com.example.pompelup.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailsSheet(
    station: Station,
    selectedFuel: Fuel,
    rank: Int?,
    onDismiss: () -> Unit,
    onRouteClick: () -> Unit,
    backendViewModel: BackendViewModel = viewModel()
) {

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    val liked = station.id in backendState.likedStationIds

    val fuelLabel = stringResource(selectedFuel.labelRes)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp
        )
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
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${station.cp.orEmpty()} " +
                        station.ville.orEmpty(),
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(12.dp))

            if (rank != null) {

                Surface(
                    shape = RoundedCornerShape(50),
                    color = PrimaryBlueLight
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
                        color = PrimaryBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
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
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (liked)
                            AccentOrange
                        else
                            SurfaceLight,
                        contentColor = TextPrimary
                    )
                ) {

                    Text(
                        text = stringResource(
                            if (liked)
                                R.string.favorites_heart_filled
                            else
                                R.string.favorites_heart_empty
                        ),
                        fontSize = 20.sp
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
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    )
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
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            if (backendState.error != null) {

                Spacer(Modifier.height(8.dp))

                Text(
                    text = backendState.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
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
                    color = PrimaryBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!station.services.isNullOrEmpty()) {

                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.map_station_services),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                station.services.forEach { service ->

                    Text(
                        text = service,
                        modifier = Modifier.padding(vertical = 4.dp),
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.map_station_source),
                fontSize = 12.sp,
                color = TextSecondary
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
        shape = RoundedCornerShape(14.dp),
        color = if (selected)
            PrimaryBlue
        else
            SurfaceLight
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
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected)
                    Color.White
                else
                    TextSecondary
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
                fontWeight = FontWeight.Bold,
                fontSize = if (price != null) 18.sp else 13.sp,
                color = when {
                    selected -> Color.White
                    rupture -> ErrorOrange
                    else -> TextPrimary
                }
            )
        }
    }
}