package com.example.pompelup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.model.Fuel
import com.example.pompelup.model.Station
import com.example.pompelup.viewmodel.BackendViewModel
import com.example.pompelup.viewmodel.FavoritesViewModel
import com.example.pompelup.ui.theme.AccentOrange
import com.example.pompelup.ui.theme.PrimaryBlue

@Composable
fun FavoritesScreen(
    selectedFuel: Fuel,
    backendViewModel: BackendViewModel,
    favoritesViewModel: FavoritesViewModel,
    onStationSelected: (Station) -> Unit,
    onLoginClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val backendState by backendViewModel.uiState
        .collectAsStateWithLifecycle()

    val favoritesState by favoritesViewModel.uiState
        .collectAsStateWithLifecycle()

    LaunchedEffect(
        backendState.user?.id,
        backendState.likedStationIds
    ) {

        favoritesViewModel.loadFavorites(
            if (backendState.isLoggedIn)
                backendState.likedStationIds
            else
                emptySet()
        )
    }

    val stations = favoritesState.stations.filter {
        it.id in backendState.likedStationIds
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        Text(
            text = stringResource(R.string.favorites_placeholder),
            modifier = Modifier.padding(16.dp),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        when {

            backendState.loading && !backendState.isLoggedIn -> {

                FavoritesMessage(
                    stringResource(R.string.favorites_loading)
                )
            }

            !backendState.isLoggedIn -> {

                AuthRequiredPrompt(
                    message = stringResource(R.string.favorites_login_required),
                    onLoginClick = onLoginClick,
                    onSignInClick = onSignInClick
                )
            }

            backendState.error != null -> {

                FavoritesMessage(
                    backendState.error.orEmpty()
                )

                TextButton(
                    onClick = {
                        backendViewModel.refreshUser()
                    }
                ) {
                    Text(stringResource(R.string.common_retry))
                }
            }

            backendState.loading || favoritesState.loading -> {

                FavoritesMessage(
                    stringResource(R.string.favorites_loading)
                )
            }

            favoritesState.error -> {

                FavoritesMessage(
                    stringResource(R.string.favorites_error)
                )

                TextButton(
                    onClick = {
                        favoritesViewModel.loadFavorites(
                            backendState.likedStationIds
                        )
                    }
                ) {
                    Text(stringResource(R.string.common_retry))
                }
            }

            backendState.likedStationIds.isEmpty() -> {

                FavoritesMessage(
                    stringResource(R.string.favorites_empty)
                )
            }

            stations.isEmpty() -> {

                FavoritesMessage(
                    stringResource(R.string.favorites_stations_unavailable)
                )
            }

            else -> {

                Text(
                    text = pluralStringResource(
                        R.plurals.favorites_count,
                        stations.size,
                        stations.size
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = stations,
                        key = { it.id }
                    ) { station ->

                        FavoriteStationCard(
                            station = station,
                            selectedFuel = selectedFuel,
                            onClick = {
                                onStationSelected(station)
                            },
                            onRemove = {
                                backendViewModel.toggleLike(station.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesMessage(
    message: String
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FavoriteStationCard(
    station: Station,
    selectedFuel: Fuel,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {

    val price = selectedFuel.getPrice(station)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = station.adresse ?: stringResource(
                            R.string.map_station_default_name
                        ),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )

                    Text(
                        text = listOf(
                            station.cp.orEmpty(),
                            station.ville.orEmpty()
                        ).joinToString(" "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }

                FavoriteButton(
                    liked = true,
                    enabled = true,
                    onClick = onRemove
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(selectedFuel.labelRes),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = if (price != null)
                        stringResource(R.string.fuel_price_format, price)
                    else
                        stringResource(R.string.common_unavailable),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )

                if (price != null) {
                    Text(
                        text = stringResource(R.string.fuel_price_unit),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            val otherFuels = Fuel.entries.filter {
                it != selectedFuel
            }

            otherFuels.chunked(3).forEach { fuels ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    fuels.forEach { fuel ->

                        val otherPrice = fuel.getPrice(station)

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {

                            Column(
                                modifier = Modifier.padding(8.dp)
                            ) {

                                Text(
                                    text = stringResource(fuel.labelRes),
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = if (otherPrice != null)
                                        stringResource(
                                            R.string.fuel_price_format,
                                            otherPrice
                                        )
                                    else
                                        stringResource(
                                            R.string.common_unavailable
                                        ),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    repeat(3 - fuels.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
fun FavoriteButton(
    liked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    IconButton(
        onClick = onClick,
        enabled = enabled
    ) {

        Text(
            text = stringResource(
                if (liked)
                    R.string.favorites_heart_filled
                else
                    R.string.favorites_heart_empty
            ),
            fontSize = 26.sp,
            color = when {
                !enabled -> Color.Gray
                liked -> AccentOrange
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}