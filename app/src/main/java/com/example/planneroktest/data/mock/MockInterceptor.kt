package com.example.planneroktest.data.mock

import com.example.planneroktest.BuildConfig
import com.example.planneroktest.data.api.model.CheckAuthCodeRequest
import com.example.planneroktest.data.api.model.RefreshRequest
import com.example.planneroktest.data.api.model.RegisterRequest
import com.example.planneroktest.data.api.model.UpdateMeRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer

/**
 * В debug сборке подменяет ответы бэкенда на локальные мок-ответы
 */
@Singleton
class MockInterceptor @Inject constructor(
    private val json: Json,
    private val state: MockState
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!BuildConfig.USE_MOCKS) return chain.proceed(request)

        val path = request.url.encodedPath
        val method = request.method.uppercase()

        // Небольшая задержка, чтобы UI выглядел реалистично
        if (BuildConfig.MOCK_DELAY_MS > 0) {
            try {
                Thread.sleep(BuildConfig.MOCK_DELAY_MS)
            } catch (_: InterruptedException) {
            }
        }

        return when {
            method == "POST" && path == "/api/v1/users/send-auth-code/" -> {
                okJson(request, code = 200, bodyJson = "{}")
            }

            method == "POST" && path == "/api/v1/users/check-auth-code/" -> {
                val body = readBody(request)
                val req = json.decodeFromString(CheckAuthCodeRequest.serializer(), body)

                if (req.code != "133337") {
                    okJson(request, code = 400, bodyJson = errorJson("Invalid code"))
                } else {
                    val lastDigit = req.phone.lastOrNull { it.isDigit() }?.digitToIntOrNull()
                    val isUserExists = (lastDigit != null && lastDigit % 2 == 0)
                    val resp = state.issueAuth(phone = req.phone, isUserExists = isUserExists)
                    okJson(request, code = 200, bodyJson = json.encodeToString(resp))
                }
            }

            method == "POST" && path == "/api/v1/users/register/" -> {
                val body = readBody(request)
                val req = json.decodeFromString(RegisterRequest.serializer(), body)

                if (req.username.equals("taken", ignoreCase = true)) {
                    okJson(request, code = 409, bodyJson = errorJson("Username already taken"))
                } else {
                    val resp = state.issueAuth(
                        phone = req.phone,
                        isUserExists = true,
                        username = req.username,
                        name = req.name
                    )
                    okJson(request, code = 200, bodyJson = json.encodeToString(resp))
                }
            }

            method == "POST" && path == "/api/v1/users/refresh-token/" -> {
                val body = readBody(request)
                val req = json.decodeFromString(RefreshRequest.serializer(), body)
                val resp = state.refresh()
                okJson(request, code = 200, bodyJson = json.encodeToString(resp))
            }

            method == "GET" && path == "/api/v1/users/me/" -> {
                if (!isAuthorized(request)) {
                    okJson(request, code = 401, bodyJson = errorJson("Unauthorized"))
                } else {
                    okJson(request, code = 200, bodyJson = json.encodeToString(state.me()))
                }
            }

            method == "PUT" && path == "/api/v1/users/me/" -> {
                if (!isAuthorized(request)) {
                    okJson(request, code = 401, bodyJson = errorJson("Unauthorized"))
                } else {
                    val body = readBody(request)
                    val req = json.decodeFromString(UpdateMeRequest.serializer(), body)
                    val updated = state.updateMe(req)
                    okJson(request, code = 200, bodyJson = json.encodeToString(updated))
                }
            }

            else -> chain.proceed(request)
        }
    }

    private fun isAuthorized(request: Request): Boolean {
        val token = request.header("Authorization")
            ?.removePrefix("Bearer")
            ?.trim()
            .orEmpty()
            .trim()

        if (token.isBlank()) return false

        if (token == state.currentAccessToken()) return true

        if (token.startsWith("mock_access_")) {
            state.syncAccessTokenFromClient(token)
            return true
        }

        return false
    }

    private fun readBody(request: Request): String {
        val body = request.body ?: return "{}"
        val buffer = Buffer()
        body.writeTo(buffer)
        return buffer.readUtf8().ifBlank { "{}" }
    }

    private fun okJson(request: Request, code: Int, bodyJson: String): Response {
        val mediaType = "application/json; charset=utf-8".toMediaType()
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code in 200..299) "OK" else "HTTP $code")
            .body(bodyJson.toResponseBody(mediaType))
            .build()
    }

    private fun errorJson(message: String): String = "{\"detail\":\"$message\"}"
}
