package com.example.pompelup.data

import com.example.pompelup.model.AddressResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface AddressApi {

    @GET("geocodage/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 5
    ): AddressResponse

    companion object {

        val instance: AddressApi = Retrofit.Builder()
            .baseUrl("https://data.geopf.fr/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AddressApi::class.java)
    }
}