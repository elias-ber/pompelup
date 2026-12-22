package com.example.pompelup.model

import com.google.gson.JsonObject

// Réponse d'OSRM : code vaut "Ok" si un itinéraire a été trouvé
data class RouteResponse(
    val code: String,
    val routes: List<Route>
)

// distance en mètres, duration en secondes, geometry : tracé GeoJSON
data class Route(
    val distance: Double,
    val duration: Double,
    val geometry: JsonObject
)