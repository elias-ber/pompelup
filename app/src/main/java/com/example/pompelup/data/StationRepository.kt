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

// Toutes demandent le jeton d'accès dans l'en-tête Authorization.
interface StationBackendService {

    // PUT : liker deux fois la même station ne crée pas de doublon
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

    // PUT : crée l'avis ou remplace celui qui existe
    @PUT("stations/{id}/review")
    suspend fun putReview(
        @Header("Authorization") authorization: String,
        @Path("id") stationId: Long,
        @Body body: ReviewRequest
    ): Review

    // PATCH : modifie seulement les champs envoyés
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

/**
 * Regroupe les deux sources liées aux stations :
 * l'API publique (prix, adresses) et notre backend (likes, avis).
 */
class StationRepository(
    private val authRepository: AuthRepository,
    backendUrl: String = BACKEND_URL
) {

    // API publique, sans authentification
    private val api = Retrofit.Builder()
        .baseUrl("https://data.economie.gouv.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StationApi::class.java)

    // Notre backend avec jeton JWT
    private val backend = Retrofit.Builder()
        .baseUrl(backendUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StationBackendService::class.java)

    // Stations dans un rayon donné autour d'une position
    suspend fun getNearbyStations(
        position: Position,
        radiusKm: Int = 5
    ): List<Station> {

        // Attention : POINT attend la longitude avant la latitude
        val where = "within_distance(" +
                "geom, " +
                "geom'POINT(${position.longitude} ${position.latitude})', " +
                "${radiusKm}km)"

        // Sans coordonnées une station ne peut pas être placée sur la carte
        return api.getStations(where).results.filter {
            it.geom != null
        }
    }

    // Détail des stations favorites : le backend ne stocke que leurs identifiants
    suspend fun getStationsByIds(
        stationIds: Set<Long>
    ): List<Station> {

        if (stationIds.isEmpty()) return emptyList()

        // Une requête par groupe de 50 pour rester sous la limite de 100 résultats
        // et éviter une URL trop longue
        val stations = stationIds.chunked(50).flatMap { ids ->

            // Exemple : "id = 123 OR id = 456"
            val where = ids.joinToString(" OR ") {
                "id = $it"
            }

            api.getStations(where).results
        }

        // L'API ne garantit pas l'ordre : on remet celui des favoris.
        // Une station absente de la réponse est ignorée.
        val stationsById = stations.associateBy { it.id }

        return stationIds.mapNotNull {
            stationsById[it]
        }
    }

    // authorized ajoute le jeton (it = "Bearer ...") et le renouvelle s'il a expiré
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