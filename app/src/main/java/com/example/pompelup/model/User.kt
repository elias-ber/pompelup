package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("mail")
    val mail: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class UpdateUserRequest(
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("mail")
    val mail: String? = null,
    @SerializedName("password")
    val password: String? = null,
    @SerializedName("currentPassword")
    val currentPassword: String? = null
)
