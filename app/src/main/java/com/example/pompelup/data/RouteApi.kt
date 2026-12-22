package com.example.pompelup.data

import com.example.pompelup.model.RouteResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// OSRM : calcul d'itinéraire en voiture
interface RouteApi {

    // coordinates : "longitude,latitude;longitude,latitude" (départ puis arrivée)
    // overview=full : tracé complet, geojson : format lu directement par MapLibre
    @GET("route/v1/driving/{coordinates}")
    suspend fun getRoute(
        @Path("coordinates") coordinates: String,
        @Query("overview") overview: String = "full",
        @Query("geometries") geometries: String = "geojson"
    ): RouteResponse

    // Une seule instance de Retrofit partagée par toute l'app
    companion object {

        val instance: RouteApi = Retrofit.Builder()
            .baseUrl("https://router.project-osrm.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RouteApi::class.java)
    }
}