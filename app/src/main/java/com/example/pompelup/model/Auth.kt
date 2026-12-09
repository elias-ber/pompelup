package com.example.pompelup.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(

    @SerializedName("username")
    val username: String,

    @SerializedName("mail")
    val mail: String,

    @SerializedName("password")
    val password: String
)

data class LoginRequest(

    @SerializedName("mail")
    val mail: String,

    @SerializedName("password")
    val password: String
)

data class RefreshTokenRequest(

    @SerializedName("refreshToken")
    val refreshToken: String
)

// Réponse de /auth/register et /auth/login
data class AuthResponse(

    @SerializedName("user")
    val user: User,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String,

    @SerializedName("tokenType")
    val tokenType: String,

    @SerializedName("expiresIn")
    val expiresIn: Int
)

// Réponse de /auth/refresh
data class TokenResponse(

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String,

    @SerializedName("tokenType")
    val tokenType: String,

    @SerializedName("expiresIn")
    val expiresIn: Int
)
