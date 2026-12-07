package com.example.pompelup.model

import com.google.gson.JsonObject

data class RouteResponse(
    val code: String,
    val routes: List<Route>
)

data class Route(
    val distance: Double,
    val duration: Double,
    val geometry: JsonObject
)