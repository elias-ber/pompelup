package com.example.pompelup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import com.example.pompelup.viewmodel.AddressViewModel
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.MapViewModel
import com.example.pompelup.viewmodel.RankingViewModel
import com.example.pompelup.ui.theme.PrimaryBlue

@Composable
fun RankingScreen(
    rankingViewModel: RankingViewModel,
    mapViewModel: MapViewModel,
    addressViewModel: AddressViewModel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel,
    onStationSelected: (Station) -> Unit,
    onLoginClick: () -> Unit,
    onSignInClick: () -> Unit
) {

    val state by rankingViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {

        TabRow(
            selectedTabIndex = state.selectedTab,
            containerColor = Color.White,
            contentColor = PrimaryBlue
        ) {

            Tab(
                selected = state.selectedTab == 0,
                onClick = {
                    rankingViewModel.selectTab(0)
                },
                text = {
                    Text(stringResource(R.string.ranking_tab))
                }
            )

            Tab(
                selected = state.selectedTab == 1,
                onClick = {
                    rankingViewModel.selectTab(1)
                },
                text = {
                    Text(stringResource(R.string.favorites_tab))
                }
            )
        }

        if (state.selectedTab == 0) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Text(
                    text = stringResource(
                        if (state.sortByPrice)
                            R.string.ranking_title_cheapest
                        else
                            R.string.ranking_title_nearest,
                        stringResource(state.selectedFuel.labelRes)
                    ),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = pluralStringResource(
                        R.plurals.ranking_station_count,
                        state.stations.size,
                        state.stations.size
                    ),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FuelSelector(
                selectedFuel = state.selectedFuel,
                onFuelSelected = {
                    mapViewModel.selectFuel(it)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                FilterChip(
                    selected = state.sortByPrice,
                    onClick = {
                        rankingViewModel.sortBy(price = true)
                    },
                    label = {
                        Text(
                            stringResource(R.string.ranking_sort_price)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = !state.sortByPrice,
                    onClick = {
                        rankingViewModel.sortBy(price = false)
                    },
                    label = {
                        Text(
                            stringResource(R.string.ranking_sort_distance)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }

            if (state.favoriteError != null) {

                Text(
                    text = state.favoriteError.orEmpty(),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            if (state.stations.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    when {

                        state.loading -> CircularProgressIndicator(
                            color = PrimaryBlue
                        )

                        state.error -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = stringResource(R.string.stations_error),
                                color = MaterialTheme.colorScheme.error
                            )

                            TextButton(
                                onClick = {
                                    mapViewModel.retry()
                                }
                            ) {
                                Text(stringResource(R.string.common_retry))
                            }
                        }

                        state.locationError -> Text(
                            text = stringResource(R.string.location_error),
                            modifier = Modifier.padding(24.dp),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        else -> Text(
                            text = stringResource(R.string.ranking_empty),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {

                    itemsIndexed(
                        items = state.stations,
                        key = { _, station -> station.id }
                    ) { index, station ->

                        RankingStationRow(
                            station = station,
                            fuel = state.selectedFuel,
                            rank = index + 1,
                            distance = state.distances[station.id],
                            liked = station.id in state.likedStationIds,
                            favoriteEnabled = state.favoritesEnabled,
                            onFavoriteClick = {
                                backendViewModel.toggleLike(station.id)
                            },
                            onClick = {
                                onStationSelected(station)
                            }
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }

            AddressSearchBar(
                addressViewModel = addressViewModel,
                onAddressSelected = { position ->
                    mapViewModel.searchAround(position)
                },
                modifier = Modifier.padding(16.dp)
            )

        } else {

            FuelSelector(
                selectedFuel = state.selectedFuel,
                onFuelSelected = {
                    mapViewModel.selectFuel(it)
                }
            )

            FavoritesScreen(
                selectedFuel = state.selectedFuel,
                backendViewModel = backendViewModel,
                favoritesViewModel = favoritesViewModel,
                onStationSelected = onStationSelected,
                onLoginClick = onLoginClick,
                onSignInClick = onSignInClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RankingStationRow(
    station: Station,
    fuel: Fuel,
    rank: Int,
    distance: Double?,
    liked: Boolean,
    favoriteEnabled: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {

    val price = fuel.getPrice(station)

    val rankColor = if (rank == 1)
        PrimaryBlue
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = stringResource(
                R.string.ranking_position,
                rank
            ),
            modifier = Modifier.width(24.dp),
            color = rankColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = station.adresse ?: stringResource(
                    R.string.map_station_default_name
                ),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            if (distance != null && distance.isFinite()) {

                Text(
                    text = stringResource(
                        R.string.ranking_distance,
                        distance
                    ),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = if (price != null)
                stringResource(R.string.fuel_price_format, price)
            else
                stringResource(R.string.common_unavailable),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (rank == 1)
                PrimaryBlue
            else
                MaterialTheme.colorScheme.onSurface
        )

        FavoriteButton(
            liked = liked,
            enabled = favoriteEnabled,
            onClick = onFavoriteClick
        )
    }
}