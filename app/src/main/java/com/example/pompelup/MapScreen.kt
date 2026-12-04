package com.example.pompelup

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pompelup.data.StationRepository
import com.example.pompelup.model.Station
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.maplibre.spatialk.geojson.Position
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle

@Composable
fun MapScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var userPosition by remember {
        mutableStateOf<Position?>(null)
    }

    var stations by remember {
        mutableStateOf<List<Station>>(emptyList())
    }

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

        StationMarker(stations)

        userPosition?.let { position ->
            UserLocationMarker(position)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        if (
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            getUserLocation(context) { position ->
                userPosition = position
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    LaunchedEffect(userPosition) {
        userPosition?.let { position ->
            mapState.animateCamera(
                CameraUpdate(
                    center = position,
                    zoom = 15.0
                )
            )
        }
    }

    LaunchedEffect(userPosition) {

        userPosition?.let { position ->

            try {
                stations = StationRepository.getNearbyStations(
                    position = position,
                    radiusKm = 5
                )

                Log.d(
                    "STATIONS",
                    "${stations.size} stations trouvées"
                )

                stations.forEach { station ->
                    Log.d(
                        "STATIONS",
                        "${station.adresse} - ${station.ville} : " +
                                "${station.gazole} €/L"
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "STATIONS",
                    "Erreur de récupération des stations",
                    e
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp),
            shape = MaterialTheme.shapes.medium,
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Text(
                text = "${stations.size} stations",
                modifier = Modifier.padding(12.dp),
                color = Color.Black
            )
        }

        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(24.dp),
            onClick = {
                getUserLocation(context) { position ->

                    val samePosition = userPosition == position

                    userPosition = position

                    if (samePosition) {
                        scope.launch {
                            mapState.animateCamera(
                                CameraUpdate(
                                    center = position,
                                    zoom = 15.0
                                )
                            )
                        }
                    }
                }
            },
            containerColor = Color.White
        ) {
            Text("GPS", color = Color.Black)
        }
    }
}