package com.example.planneroktest.data.repo

import com.example.planneroktest.data.api.PlannerOkApi
import com.example.planneroktest.data.api.model.AvatarUpload
import com.example.planneroktest.data.api.model.UpdateMeRequest
import com.example.planneroktest.data.model.UserProfile
import com.example.planneroktest.data.storage.ProfileCache
import com.example.planneroktest.data.storage.TokenStore
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    @Named("authApi") private val api: PlannerOkApi,
    private val cache: ProfileCache,
    private val tokenStore: TokenStore
) {

    suspend fun getCached(): UserProfile? = cache.get()

    suspend fun refresh(): UserProfile {
        val cached = cache.get()
        val me = api.me()
        val profile = UserProfile(
            id = me.id,
            phone = me.phone.orEmpty(),
            username = me.username.orEmpty(),
            name = me.name.orEmpty(),
            city = me.city,
            birthday = me.birthday,
            about = me.about,
            avatarUrl = me.avatar?.url ?: cached?.avatarUrl
        )
        cache.save(profile)
        return profile
    }

    suspend fun update(
        name: String,
        city: String?,
        birthday: String?,
        about: String?,
        avatarFileName: String?,
        avatarBase64: String?,
        avatarLocalUri: String?
    ): UserProfile {
        val cached = cache.get()
        val req = UpdateMeRequest(
            name = name,
            city = city?.takeIf { it.isNotBlank() },
            birthday = birthday?.takeIf { it.isNotBlank() },
            about = about?.takeIf { it.isNotBlank() },
            avatar = if (!avatarFileName.isNullOrBlank() && !avatarBase64.isNullOrBlank()) {
                AvatarUpload(filename = avatarFileName, base64 = avatarBase64)
            } else null
        )
        val me = api.updateMe(req)
        val profile = UserProfile(
            id = me.id,
            phone = me.phone.orEmpty(),
            username = me.username.orEmpty(),
            name = me.name.orEmpty(),
            city = me.city,
            birthday = me.birthday,
            about = me.about,
            avatarUrl = me.avatar?.url ?: avatarLocalUri ?: cached?.avatarUrl
        )
        cache.save(profile)
        return profile
    }

    suspend fun logout() {
        tokenStore.clear()
        cache.clear()
    }
}
