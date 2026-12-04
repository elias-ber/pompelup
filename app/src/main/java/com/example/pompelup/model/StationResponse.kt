package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class StationResponse(

    @SerializedName("total_count")
    val totalCount: Int,

    val results: List<Station>
)