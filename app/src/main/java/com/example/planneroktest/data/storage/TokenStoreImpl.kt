package com.example.planneroktest.data.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenStoreImpl @Inject constructor(
    private val context: Context
) : TokenStore {

    private val keyAccess = stringPreferencesKey("access_token")
    private val keyRefresh = stringPreferencesKey("refresh_token")

    override suspend fun getTokens(): Tokens? {
        val prefs = context.appDataStore.data.first()
        val access = prefs[keyAccess]
        val refresh = prefs[keyRefresh]
        if (access.isNullOrBlank() && refresh.isNullOrBlank()) return null
        return Tokens(accessToken = access.orEmpty(), refreshToken = refresh.orEmpty())
    }

    override suspend fun saveTokens(tokens: Tokens) {
        context.appDataStore.edit { prefs ->
            prefs[keyAccess] = tokens.accessToken
            prefs[keyRefresh] = tokens.refreshToken
        }
    }

    override suspend fun clear() {
        context.appDataStore.edit { prefs ->
            prefs.remove(keyAccess)
            prefs.remove(keyRefresh)
        }
    }
}
