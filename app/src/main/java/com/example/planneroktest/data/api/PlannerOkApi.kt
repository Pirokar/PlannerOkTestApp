package com.example.planneroktest.data.api

import com.example.planneroktest.data.api.model.AuthResponse
import com.example.planneroktest.data.api.model.CheckAuthCodeRequest
import com.example.planneroktest.data.api.model.MeResponse
import com.example.planneroktest.data.api.model.RefreshRequest
import com.example.planneroktest.data.api.model.RegisterRequest
import com.example.planneroktest.data.api.model.SendAuthCodeRequest
import com.example.planneroktest.data.api.model.UpdateMeRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT

interface PlannerOkApi {

    @Headers("No-Auth: true")
    @POST("/api/v1/users/send-auth-code/")
    suspend fun sendAuthCode(@Body body: SendAuthCodeRequest)

    @Headers("No-Auth: true")
    @POST("/api/v1/users/check-auth-code/")
    suspend fun checkAuthCode(@Body body: CheckAuthCodeRequest): AuthResponse

    @Headers("No-Auth: true")
    @POST("/api/v1/users/register/")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @Headers("No-Auth: true")
    @POST("/api/v1/users/refresh-token/")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    @GET("/api/v1/users/me/")
    suspend fun me(): MeResponse

    @PUT("/api/v1/users/me/")
    suspend fun updateMe(@Body body: UpdateMeRequest): MeResponse
}
