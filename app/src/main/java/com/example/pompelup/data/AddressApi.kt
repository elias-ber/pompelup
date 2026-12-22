package com.example.pompelup.data

import com.example.pompelup.model.AddressResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// API de géocodage de la Géoplateforme (IGN) : transforme un texte en adresses avec coordonnées
interface AddressApi {

    @GET("geocodage/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 5
    ): AddressResponse

    // Une seule instance de Retrofit partagée par toute l'app
    companion object {

        val instance: AddressApi = Retrofit.Builder()
            .baseUrl("https://data.geopf.fr/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AddressApi::class.java)
    }
}