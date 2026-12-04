package com.example.pompelup

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.spatialk.geojson.Position

@Composable
fun UserLocationMarker(position: Position) {

    val source = rememberGeoJsonSource(
        GeoJsonData.JsonString(
            """
            {
                "type": "Point",
                "coordinates": [
                    ${position.longitude},
                    ${position.latitude}
                ]
            }
            """.trimIndent()
        )
    )

    CircleLayer(
        id = "user-location-halo",
        source = source,
        radius = const(25.dp),
        color = const(Color(0xFF4285F4)),
        opacity = const(0.15f)
    )

    CircleLayer(
        id = "user-location",
        source = source,
        radius = const(9.dp),
        color = const(Color(0xFF4285F4)),
        strokeColor = const(Color.White),
        strokeWidth = const(3.dp)
    )
}