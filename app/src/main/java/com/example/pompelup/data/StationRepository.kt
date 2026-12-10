package com.example.pompelup.data

import com.example.pompelup.model.PatchReviewRequest
import com.example.pompelup.model.Review
import com.example.pompelup.model.ReviewRequest
import com.example.pompelup.model.Station
import org.maplibre.spatialk.geojson.Position
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path

interface StationBackendService {

    @PUT("stations/{id}/like")
    suspend fun likeStation(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long
    )

    @DELETE("stations/{id}/like")
    suspend fun unlikeStation(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long
    )

    @PUT("stations/{id}/review")
    suspend fun putReview(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long,
        @Body body: ReviewRequest
    ): Review

    @PATCH("stations/{id}/review")
    suspend fun patchReview(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long,
        @Body body: PatchReviewRequest
    ): Review

    @DELETE("stations/{id}/review")
    suspend fun deleteReview(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long
    )
}

class StationRepository(
    private val authRepository: AuthRepository,
    backendUrl: String = BACKEND_URL
) {

    private val api = Retrofit.Builder()
        .baseUrl("https://data.economie.gouv.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StationApi::class.java)

    private val backend = Retrofit.Builder()
        .baseUrl(backendUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StationBackendService::class.java)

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

    suspend fun getStationsByIds(
        stationIds: Set<Long>
    ): List<Station> {

        if (stationIds.isEmpty()) return emptyList()

        val stations = stationIds.chunked(50).flatMap { ids ->

            val where = ids.joinToString(" OR ") {
                "id = $it"
            }

            api.getStations(where).results
        }

        val stationsById = stations.associateBy { it.id }

        return stationIds.mapNotNull {
            stationsById[it]
        }
    }

    suspend fun likeStation(stationId: Long) =
        authRepository.authorized {
            backend.likeStation(it, stationId)
        }

    suspend fun unlikeStation(stationId: Long) =
        authRepository.authorized {
            backend.unlikeStation(it, stationId)
        }

    suspend fun putReview(
        stationId: Long,
        rating: Int,
        comment: String?
    ): Review =
        authRepository.authorized {
            backend.putReview(
                it,
                stationId,
                ReviewRequest(rating, comment)
            )
        }

    suspend fun patchReview(
        stationId: Long,
        rating: Int? = null,
        comment: String? = null
    ): Review =
        authRepository.authorized {
            backend.patchReview(
                it,
                stationId,
                PatchReviewRequest(rating, comment)
            )
        }

    suspend fun deleteReview(stationId: Long) =
        authRepository.authorized {
            backend.deleteReview(it, stationId)
        }
}