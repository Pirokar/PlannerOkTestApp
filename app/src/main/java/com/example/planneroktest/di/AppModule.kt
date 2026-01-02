package com.example.planneroktest.di

import android.content.Context
import com.example.planneroktest.BuildConfig
import com.example.planneroktest.data.ApiConfig
import com.example.planneroktest.data.api.PlannerOkApi
import com.example.planneroktest.data.mock.MockInterceptor
import com.example.planneroktest.data.network.AuthHeaderInterceptor
import com.example.planneroktest.data.network.RefreshTokenAuthenticator
import com.example.planneroktest.data.storage.ProfileCache
import com.example.planneroktest.data.storage.ProfileCacheImpl
import com.example.planneroktest.data.storage.TokenStore
import com.example.planneroktest.data.storage.TokenStoreImpl
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideTokenStore(@ApplicationContext context: Context): TokenStore =
        TokenStoreImpl(context)

    @Provides
    @Singleton
    fun provideProfileCache(@ApplicationContext context: Context, json: Json): ProfileCache =
        ProfileCacheImpl(context, json)

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

    @Provides
    @Singleton
    @Named("publicOkHttp")
    fun providePublicOkHttp(
        logging: HttpLoggingInterceptor,
        mockInterceptor: MockInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .apply { if (BuildConfig.USE_MOCKS) addInterceptor(mockInterceptor) }
        .build()

    @Provides
    @Singleton
    @Named("authOkHttp")
    fun provideAuthOkHttp(
        logging: HttpLoggingInterceptor,
        authHeaderInterceptor: AuthHeaderInterceptor,
        authenticator: RefreshTokenAuthenticator,
        mockInterceptor: MockInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authHeaderInterceptor)
        .addInterceptor(logging)
        .apply { if (BuildConfig.USE_MOCKS) addInterceptor(mockInterceptor) }
        .authenticator(authenticator)
        .build()

    @Provides
    @Singleton
    @Named("publicRetrofit")
    fun providePublicRetrofit(
        json: Json,
        @Named("publicOkHttp") client: OkHttpClient
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @Named("authRetrofit")
    fun provideAuthRetrofit(
        json: Json,
        @Named("authOkHttp") client: OkHttpClient
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @Named("publicApi")
    fun providePublicApi(@Named("publicRetrofit") retrofit: Retrofit): PlannerOkApi =
        retrofit.create(PlannerOkApi::class.java)

    @Provides
    @Singleton
    @Named("authApi")
    fun provideAuthApi(@Named("authRetrofit") retrofit: Retrofit): PlannerOkApi =
        retrofit.create(PlannerOkApi::class.java)
}
