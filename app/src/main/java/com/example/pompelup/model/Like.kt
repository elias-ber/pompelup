package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class Like(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("station_id")
    val stationId: Long,
    @SerializedName("created_at")
    val createdAt: String
)
