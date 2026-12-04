package com.example.pompelup.data

import com.example.pompelup.model.StationResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface StationApi {

    @GET("api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records")
    suspend fun getStations(
        @Query("where") where: String,
        @Query("limit") limit: Int = 100
    ): StationResponse
}