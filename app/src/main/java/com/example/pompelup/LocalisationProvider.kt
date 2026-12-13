package com.example.pompelup

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.maplibre.spatialk.geojson.Position

fun getUserLocation(
    context: Context,
    onLocationReceived: (Position) -> Unit,
    onError: () -> Unit
) {
    val finePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarsePermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!finePermission && !coarsePermission) {
        onError()
        return
    }

    val client = LocationServices
        .getFusedLocationProviderClient(context)

    client.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->
        if (location != null) {
            onLocationReceived(
                Position(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            )
        } else {
            // Localisation désactivée ou position introuvable
            onError()
        }
    }.addOnFailureListener {
        onError()
    }
}