package com.example.planneroktest.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: Long? = null,
    val phone: String = "",
    val username: String = "",
    val name: String = "",
    val city: String? = null,
    val birthday: String? = null,
    val about: String? = null,
    val avatarUrl: String? = null
)
