package com.wmpcreative.pcdt_member.data.api

import com.wmpcreative.pcdt_member.BuildConfig
import com.wmpcreative.pcdt_member.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object AppJson {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        encodeDefaults = true
    }
}

fun createPcdtApi(
    tokenStore: TokenStore,
    onUnauthorized: () -> Unit = {},
): PcdtApi {
    val authInterceptor = Interceptor { chain ->
        val token = runBlocking { tokenStore.getToken() }
        val req = if (!token.isNullOrBlank()) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            chain.request().newBuilder()
                .header("Accept", "application/json")
                .build()
        }
        val response = chain.proceed(req)
        if (response.code == 401) {
            runBlocking { tokenStore.clear() }
            onUnauthorized()
        }
        response
    }

    val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val contentType = "application/json".toMediaType()
    return Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE)
        .client(client)
        .addConverterFactory(AppJson.json.asConverterFactory(contentType))
        .build()
        .create(PcdtApi::class.java)
}
