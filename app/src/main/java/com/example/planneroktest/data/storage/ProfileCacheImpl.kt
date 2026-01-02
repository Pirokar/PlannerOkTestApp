package com.example.planneroktest.data.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.planneroktest.data.model.UserProfile
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Singleton
class ProfileCacheImpl @Inject constructor(
    private val context: Context,
    private val json: Json
) : ProfileCache {

    private val keyProfile = stringPreferencesKey("cached_profile_json")

    override suspend fun get(): UserProfile? {
        val prefs = context.appDataStore.data.first()
        val raw = prefs[keyProfile] ?: return null
        return runCatching { json.decodeFromString<UserProfile>(raw) }.getOrNull()
    }

    override suspend fun save(profile: UserProfile) {
        context.appDataStore.edit { prefs ->
            prefs[keyProfile] = json.encodeToString(profile)
        }
    }

    override suspend fun clear() {
        context.appDataStore.edit { prefs ->
            prefs.remove(keyProfile)
        }
    }
}
