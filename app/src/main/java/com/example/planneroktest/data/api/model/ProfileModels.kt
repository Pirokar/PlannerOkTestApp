package com.example.planneroktest.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AvatarDto(
    val url: String? = null,
    val filename: String? = null
)

@Serializable
data class MeResponse(
    val id: Long? = null,
    val phone: String? = null,
    val username: String? = null,
    val name: String? = null,
    val city: String? = null,
    val birthday: String? = null,
    val about: String? = null,
    val avatar: AvatarDto? = null
)

@Serializable
data class AvatarUpload(
    val filename: String,
    val base64: String
)

@Serializable
data class UpdateMeRequest(
    val name: String,
    val city: String? = null,
    val birthday: String? = null,
    val about: String? = null,
    val avatar: AvatarUpload? = null
)
