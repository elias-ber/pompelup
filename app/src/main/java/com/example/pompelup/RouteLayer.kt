package com.example.pompelup

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pompelup.model.Route
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import com.example.pompelup.ui.theme.PrimaryBlue

@Composable
fun RouteLayer(route: Route) {

    val source = rememberGeoJsonSource(
        GeoJsonData.JsonString(
            route.geometry.toString()
        )
    )

    // Ligne blanche plus large, dessinée dessous pour faire un contour
    LineLayer(
        id = "route-border",
        source = source,
        color = const(Color.White),
        width = const(9.dp)
    )

    LineLayer(
        id = "route",
        source = source,
        color = const(PrimaryBlue),
        width = const(5.dp)
    )
}