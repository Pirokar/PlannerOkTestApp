package com.example.planneroktest.data.network

import com.example.planneroktest.data.storage.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefreshTokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val tokenRefresher: TokenRefresher
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header(Headers.NO_AUTH) != null) return null

        if (responseCount(response) >= 2) return null

        val current = runBlocking { tokenStore.getTokens() } ?: return null
        val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

        if (!current.accessToken.isBlank() && requestToken != null && requestToken != current.accessToken) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${current.accessToken}")
                .build()
        }

        val refreshed = runBlocking { tokenRefresher.refresh() } ?: return null
        if (refreshed.accessToken.isBlank()) return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer ${refreshed.accessToken}")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
