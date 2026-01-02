package com.example.planneroktest.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendAuthCodeRequest(
    val phone: String
)

@Serializable
data class CheckAuthCodeRequest(
    val phone: String,
    val code: String
)

@Serializable
data class RegisterRequest(
    val phone: String,
    val name: String,
    val username: String
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class AuthResponse(
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    @SerialName("user_id")
    val userId: Long? = null,
    @SerialName("is_user_exists")
    val isUserExists: Boolean? = null
)
