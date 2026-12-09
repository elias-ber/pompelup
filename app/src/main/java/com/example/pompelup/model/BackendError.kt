package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class BackendError(
    @SerializedName("error")
    val error: String?,
    @SerializedName("details")
    val details: List<BackendErrorDetail>?
)

data class BackendErrorDetail(
    @SerializedName("field")
    val field: String?,
    @SerializedName("message")
    val message: String
)
