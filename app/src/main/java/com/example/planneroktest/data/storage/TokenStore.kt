package com.example.planneroktest.data.storage

data class Tokens(
    val accessToken: String,
    val refreshToken: String
)

interface TokenStore {
    suspend fun getTokens(): Tokens?
    suspend fun saveTokens(tokens: Tokens)
    suspend fun clear()
}
