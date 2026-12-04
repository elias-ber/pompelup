package com.example.pompelup.data

import com.example.pompelup.model.Station
import org.maplibre.spatialk.geojson.Position
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object StationRepository {

    private val api = Retrofit.Builder()
        .baseUrl("https://data.economie.gouv.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StationApi::class.java)

    suspend fun getNearbyStations(
        position: Position,
        radiusKm: Int = 5
    ): List<Station> {

        val where = "within_distance(" +
                "geom, " +
                "geom'POINT(${position.longitude} ${position.latitude})', " +
                "${radiusKm}km)"

        return api.getStations(where).results.filter {
            it.geom != null
        }
    }
}