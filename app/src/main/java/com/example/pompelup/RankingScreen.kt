package com.example.pompelup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.viewmodel.MapViewModel

@Composable
fun RankingScreen(
    mapViewModel: MapViewModel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel,
    onStationSelected: (Station) -> Unit,
    onAuthRequested: (AuthDestination) -> Unit
) {

    val state by mapViewModel.uiState.collectAsStateWithLifecycle()

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    var sortByPrice by rememberSaveable {
        mutableStateOf(true)
    }

    val stations = if (sortByPrice) {
        state.rankedStations
    } else {
        state.nearestStations
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = Color(0xFF2457FF)
        ) {

            Tab(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                },
                text = {
                    Text(stringResource(R.string.ranking_tab))
                }
            )

            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                },
                text = {
                    Text(stringResource(R.string.favorites_tab))
                }
            )
        }

        if (selectedTab == 0) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Text(
                    text = stringResource(
                        if (sortByPrice)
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
                        stations.size,
                        stations.size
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
                    selected = sortByPrice,
                    onClick = {
                        sortByPrice = true
                    },
                    label = {
                        Text(
                            stringResource(R.string.ranking_sort_price)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2457FF),
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = !sortByPrice,
                    onClick = {
                        sortByPrice = false
                    },
                    label = {
                        Text(
                            stringResource(R.string.ranking_sort_distance)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2457FF),
                        selectedLabelColor = Color.White
                    )
                )
            }

            if (backendState.error != null) {

                Text(
                    text = backendState.error.orEmpty(),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            if (stations.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = stringResource(R.string.ranking_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                        items = stations,
                        key = { _, station -> station.id }
                    ) { index, station ->

                        RankingStationRow(
                            station = station,
                            fuel = state.selectedFuel,
                            rank = index + 1,
                            distance = state.distances[station.id],
                            liked = station.id in backendState.likedStationIds,
                            favoriteEnabled = backendState.isLoggedIn &&
                                    !backendState.loading,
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
                onLoginClick = {
                    onAuthRequested(AuthDestination.LOGIN)
                },
                onSignInClick = {
                    onAuthRequested(AuthDestination.SIGN_IN)
                },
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
        Color(0xFF2457FF)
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
                Color(0xFF2457FF)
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