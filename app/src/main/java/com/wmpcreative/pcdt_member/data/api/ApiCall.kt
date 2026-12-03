package com.wmpcreative.pcdt_member.data.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException

suspend fun <T> apiCall(block: suspend () -> ApiEnvelope<T>): T {
    try {
        val envelope = block()
        val data = envelope.data
        if (data != null) return data
        throw ApiException(envelope.message ?: "Empty response")
    } catch (e: ApiException) {
        throw e
    } catch (e: HttpException) {
        val raw = e.response()?.errorBody()?.string().orEmpty()
        val parsed = runCatching {
            Json { ignoreUnknownKeys = true }.parseToJsonElement(raw).jsonObject
        }.getOrNull()
        val message = parsed?.get("message")?.jsonPrimitive?.content
            ?: e.message()
            ?: "Request failed"
        val code = parsed?.get("code")?.jsonPrimitive?.content
        throw ApiException(message, statusCode = e.code(), code = code)
    } catch (e: Exception) {
        throw ApiException(e.message ?: "Network error")
    }
}

suspend fun <T> apiCallMessage(block: suspend () -> ApiEnvelope<T>): Pair<T?, String?> {
    try {
        val envelope = block()
        return envelope.data to envelope.message
    } catch (e: HttpException) {
        val raw = e.response()?.errorBody()?.string().orEmpty()
        val parsed = runCatching {
            Json { ignoreUnknownKeys = true }.parseToJsonElement(raw).jsonObject
        }.getOrNull()
        val message = parsed?.get("message")?.jsonPrimitive?.content ?: e.message()
        val code = parsed?.get("code")?.jsonPrimitive?.content
        throw ApiException(message ?: "Request failed", statusCode = e.code(), code = code)
    }
}
