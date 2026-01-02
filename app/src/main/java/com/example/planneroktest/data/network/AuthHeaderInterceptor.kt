package com.example.planneroktest.data.network

import com.example.planneroktest.data.storage.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthHeaderInterceptor @Inject constructor(
    private val tokenStore: TokenStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        if (original.header(Headers.NO_AUTH) != null) {
            return chain.proceed(original)
        }

        val tokens = runBlocking { tokenStore.getTokens() }
        val access = tokens?.accessToken

        val authed = if (!access.isNullOrBlank()) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $access")
                .build()
        } else original

        return chain.proceed(authed)
    }
}

object Headers {
    const val NO_AUTH = "No-Auth"
}
