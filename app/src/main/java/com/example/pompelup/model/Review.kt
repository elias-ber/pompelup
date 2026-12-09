package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class Review(

    @SerializedName("id")
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("station_id")
    val stationId: Long,
    @SerializedName("comment")
    val comment: String?,
    @SerializedName("rating")
    val rating: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class ReviewRequest(
    @SerializedName("rating")
    val rating: Int,
    @SerializedName("comment")
    val comment: String? = null
)

// PATCH : seuls les champs non nuls sont modifiés
data class PatchReviewRequest(
    @SerializedName("rating")
    val rating: Int? = null,
    @SerializedName("comment")
    val comment: String? = null
)
