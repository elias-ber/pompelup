package com.example.pompelup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pompelup.viewmodel.MapViewModel
import org.maplibre.spatialk.geojson.Position
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import org.maplibre.compose.style.BaseStyle
import kotlin.math.roundToInt

@Composable
fun MapScreen(
    mapViewModel: MapViewModel
) {

    val context = LocalContext.current

    val state by mapViewModel.uiState.collectAsStateWithLifecycle()

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(
            "https://tiles.openfreemap.org/styles/positron"
        ),
        initialCameraPosition = CameraPosition(
            center = Position(
                latitude = 48.8566,
                longitude = 2.3522
            ),
            zoom = 12.0
        )
    ) {

        state.route?.let {RouteLayer(it)}

        state.userPosition?.let {UserLocationMarker(it)}
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            if (
                permissions[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true ||
                permissions[
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ] == true
            ) {

                getUserLocation(context) { position ->
                    mapViewModel.updateUserPosition(position)
                }
            }
        }

    fun requestLocation() {

        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (finePermission || coarsePermission) {

            getUserLocation(context) { position ->
                mapViewModel.updateUserPosition(position)
            }

        } else {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {

        if (state.userPosition == null &&
            state.searchPosition == null
        ) {
            requestLocation()
        }
    }

    LaunchedEffect(state.cameraRequest) {

        state.searchPosition?.let { position ->

            mapState.animateCamera(
                CameraUpdate(
                    center = position,
                    zoom = 13.0
                )
            )
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState
        ) {

            include(MapOverlay.Default)

            state.stations.forEach { station ->

                station.geom?.let { geom ->

                    key(station.id) {

                        StationMarker(
                            price = state.selectedFuel.getPrice(station),
                            isCheap = station.id in state.cheapestIds,
                            modifier = Modifier.placedAt(
                                position = Position(
                                    latitude = geom.lat,
                                    longitude = geom.lon
                                ),
                                alignment = Alignment.Center
                            ),
                            onClick = {
                                mapViewModel.selectStation(station)
                            }
                        )
                    }
                }
            }
        }

        FuelSelector(
            selectedFuel = state.selectedFuel,
            onFuelSelected = {
                mapViewModel.selectFuel(it)
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {

            FloatingActionButton(
                onClick = {
                    requestLocation()
                },
                containerColor = Color.White
            ) {

                Text(
                    text = stringResource(R.string.map_gps),
                    color = Color(0xFF2457FF)
                )
            }

            Spacer(Modifier.height(12.dp))

            if (state.loading || state.error) {

                StationsStatus(
                    loading = state.loading,
                    onRetry = {
                        mapViewModel.retry()
                    }
                )

                Spacer(Modifier.height(12.dp))
            }

            if (state.destination != null) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {

                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            when {

                                state.routeLoading -> {

                                    Text(
                                        text = stringResource(
                                            R.string.map_route_loading
                                        ),
                                        color = Color.Black
                                    )
                                }

                                state.routeError -> {

                                    Text(
                                        text = stringResource(
                                            R.string.map_route_error
                                        ),
                                        color = Color(0xFFB34300)
                                    )
                                }

                                else -> {

                                    state.route?.let { route ->

                                        val minutes =
                                            (route.duration / 60)
                                                .roundToInt()
                                                .coerceAtLeast(1)

                                        Text(
                                            text = stringResource(
                                                R.string.map_route_duration,
                                                minutes
                                            ),
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2457FF)
                                        )

                                        Text(
                                            text = stringResource(
                                                R.string.map_route_distance,
                                                route.distance / 1000
                                            ),
                                            color = Color(0xFF68707C)
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                mapViewModel.clearRoute()
                            }
                        ) {

                            Text(
                                text = stringResource(
                                    R.string.common_close
                                ),
                                color = Color(0xFF2457FF)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
            AddressSearchBar(
                onAddressSelected = { position ->
                    mapViewModel.searchAround(position)
                }
            )
        }
    }

    state.selectedStation?.let { station ->

        val index = state.rankedStations.indexOfFirst {
            it.id == station.id
        }

        StationDetailsSheet(
            station = station,
            selectedFuel = state.selectedFuel,
            rank = if (index >= 0) index + 1 else null,
            onDismiss = {
                mapViewModel.selectStation(null)
            },
            onRouteClick = {
                mapViewModel.loadRoute(station)
            }
        )
    }
}

@Composable
private fun StationsStatus(
    loading: Boolean,
    onRetry: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 4.dp
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(
                    if (loading)
                        R.string.stations_loading
                    else
                        R.string.stations_error
                ),
                modifier = Modifier.weight(1f),
                color = if (loading) Color.Black else Color(0xFFB34300)
            )

            if (!loading) {

                TextButton(onClick = onRetry) {
                    Text(
                        text = stringResource(R.string.common_retry),
                        color = PrimaryBlue
                    )
                }
            }
        }
    }
}
