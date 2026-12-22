package com.example.pompelup.data

import com.example.pompelup.model.StationResponse
import retrofit2.http.GET
import retrofit2.http.Query

// API publique des prix des carburants (data.economie.gouv.fr)
interface StationApi {

    // where : filtre proche du SQL, construit dans StationRepository
    // limit : 100 est le maximum accepté par l'API pour une requête
    @GET("api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records")
    suspend fun getStations(
        @Query("where") where: String,
        @Query("limit") limit: Int = 100
    ): StationResponse
}