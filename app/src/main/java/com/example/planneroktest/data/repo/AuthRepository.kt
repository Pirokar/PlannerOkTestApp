package com.example.planneroktest.data.repo

import com.example.planneroktest.data.api.PlannerOkApi
import com.example.planneroktest.data.api.model.CheckAuthCodeRequest
import com.example.planneroktest.data.api.model.RegisterRequest
import com.example.planneroktest.data.api.model.SendAuthCodeRequest
import com.example.planneroktest.data.storage.TokenStore
import com.example.planneroktest.data.storage.Tokens
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    @Named("publicApi") private val api: PlannerOkApi,
    private val tokenStore: TokenStore
) {

    suspend fun sendAuthCode(phone: String) {
        api.sendAuthCode(SendAuthCodeRequest(phone = phone))
    }

    suspend fun checkAuthCode(phone: String, code: String): CheckResult {
        val resp = api.checkAuthCode(CheckAuthCodeRequest(phone = phone, code = code))
        tokenStore.saveTokens(Tokens(resp.accessToken, resp.refreshToken))
        return CheckResult(
            userId = resp.userId,
            isUserExists = resp.isUserExists == true
        )
    }

    suspend fun register(phone: String, name: String, username: String): Long? {
        val resp = api.register(RegisterRequest(phone = phone, name = name, username = username))
        tokenStore.saveTokens(Tokens(resp.accessToken, resp.refreshToken))
        return resp.userId
    }
}

data class CheckResult(
    val userId: Long?,
    val isUserExists: Boolean
)
