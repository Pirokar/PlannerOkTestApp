package com.example.planneroktest.data.network

import com.example.planneroktest.data.api.PlannerOkApi
import com.example.planneroktest.data.api.model.RefreshRequest
import com.example.planneroktest.data.storage.TokenStore
import com.example.planneroktest.data.storage.Tokens
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class TokenRefresher @Inject constructor(
    @Named("publicApi")
    private val publicApi: PlannerOkApi,
    private val tokenStore: TokenStore
) {
    private val mutex = Mutex()
    private var lastRefreshTokenUsed: String? = null

    suspend fun refresh(): Tokens? = mutex.withLock {
        val current = tokenStore.getTokens() ?: return null

        if (current.refreshToken.isBlank()) return null

        if (lastRefreshTokenUsed == current.refreshToken) {
            return tokenStore.getTokens()
        }

        lastRefreshTokenUsed = current.refreshToken

        val resp = publicApi.refresh(RefreshRequest(refreshToken = current.refreshToken))
        val updated = Tokens(accessToken = resp.accessToken, refreshToken = resp.refreshToken)

        tokenStore.saveTokens(updated)

        return updated
    }
}
