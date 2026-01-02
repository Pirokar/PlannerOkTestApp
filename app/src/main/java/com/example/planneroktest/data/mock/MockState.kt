package com.example.planneroktest.data.mock

import com.example.planneroktest.data.api.model.AuthResponse
import com.example.planneroktest.data.api.model.AvatarDto
import com.example.planneroktest.data.api.model.MeResponse
import com.example.planneroktest.data.api.model.UpdateMeRequest
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockState @Inject constructor() {

    private val seq = AtomicLong(1L)
    private val accessToken = AtomicReference("mock_access_1")
    private val refreshToken = AtomicReference("mock_refresh_1")

    private val profile = AtomicReference(
        MeResponse(
            id = 1,
            phone = "+79990000000",
            username = "mock_user",
            name = "Mock User",
            city = "Amsterdam",
            birthday = "1990-01-01",
            about = "Это мок-профиль. Его можно редактировать даже без интернета.",
            avatar = AvatarDto(url = null, filename = null)
        )
    )

    fun currentAccessToken(): String = accessToken.get()

    fun syncAccessTokenFromClient(token: String) {
        if (token.isNotBlank()) accessToken.set(token)
    }

    fun issueAuth(
        phone: String,
        isUserExists: Boolean,
        username: String? = null,
        name: String? = null
    ): AuthResponse {
        val n = seq.incrementAndGet()
        val newAccess = "mock_access_$n"
        val newRefresh = "mock_refresh_$n"
        accessToken.set(newAccess)
        refreshToken.set(newRefresh)

        val current = profile.get()
        profile.set(
            current.copy(
                phone = phone,
                username = username ?: current.username,
                name = name ?: current.name
            )
        )

        return AuthResponse(
            accessToken = newAccess,
            refreshToken = newRefresh,
            userId = profile.get().id ?: 1L,
            isUserExists = isUserExists
        )
    }

    fun refresh(): AuthResponse {
        val currentPhone = profile.get().phone.orEmpty().ifBlank { "+79990000000" }
        return issueAuth(phone = currentPhone, isUserExists = true)
            .copy(isUserExists = null)
    }

    fun me(): MeResponse = profile.get()

    fun updateMe(req: UpdateMeRequest): MeResponse {
        val current = profile.get()
        val updated = current.copy(
            name = req.name,
            city = req.city,
            birthday = req.birthday,
            about = req.about,
            avatar = if (req.avatar != null) {
                AvatarDto(url = current.avatar?.url, filename = req.avatar.filename)
            } else current.avatar
        )
        profile.set(updated)
        return updated
    }
}
