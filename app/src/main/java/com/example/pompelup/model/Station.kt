package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class Geom(
    val lon: Double,
    val lat: Double
)

data class Station(
    val id: Long,
    val adresse: String?,
    val ville: String?,
    val cp: String?,
    val geom: Geom?,

    @SerializedName("gazole_prix")
    val gazole: Double?,

    @SerializedName("sp95_prix")
    val sp95: Double?,

    @SerializedName("sp98_prix")
    val sp98: Double?,

    @SerializedName("e10_prix")
    val e10: Double?,

    @SerializedName("e85_prix")
    val e85: Double?,

    @SerializedName("gplc_prix")
    val gplc: Double?,

    @SerializedName("gazole_maj")
    val gazoleMaj: String?,

    @SerializedName("sp95_maj")
    val sp95Maj: String?,

    @SerializedName("sp98_maj")
    val sp98Maj: String?,

    @SerializedName("e10_maj")
    val e10Maj: String?,

    @SerializedName("e85_maj")
    val e85Maj: String?,

    @SerializedName("gplc_maj")
    val gplcMaj: String?,

    @SerializedName("carburants_rupture_temporaire")
    val ruptureTemporaire: String?,

    @SerializedName("carburants_rupture_definitive")
    val ruptureDefinitive: String?,

    @SerializedName("services_service")
    val services: List<String>?,

    @SerializedName("horaires_automate_24_24")
    val automate24h: String?,

    val horaires: String?
)