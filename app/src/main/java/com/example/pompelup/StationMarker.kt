package com.example.pompelup

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pompelup.model.Station
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.expressions.dsl.const

@Composable
fun StationMarker(stations: List<Station>) {

    val coordinates = stations.mapNotNull { station ->
        station.geom?.let {
            "[${it.lon}, ${it.lat}]"
        }
    }.joinToString(",")

    val geoJson = """
        {
            "type": "MultiPoint",
            "coordinates": [$coordinates]
        }
    """.trimIndent()

    val source = rememberGeoJsonSource(
        GeoJsonData.JsonString(geoJson)
    )

    CircleLayer(
        id = "stations",
        source = source,
        radius = const(8.dp),
        color = const(Color(0xFFFF9800)),
        strokeColor = const(Color.White),
        strokeWidth = const(2.dp)
    )
}