package com.wmpcreative.pcdt_member.ui.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun JsonObject.str(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

fun JsonObject.int(key: String): Int? =
    this[key]?.jsonPrimitive?.intOrNull

fun JsonObject.double(key: String): Double? =
    this[key]?.jsonPrimitive?.doubleOrNull

fun JsonObject.obj(key: String): JsonObject? =
    this[key]?.let { runCatching { it.jsonObject }.getOrNull() }

fun JsonObject.arr(key: String): List<JsonObject> {
    val el = this[key] ?: return emptyList()
    val array = runCatching { el.jsonArray }.getOrNull() ?: return emptyList()
    return array.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
}

fun JsonElement?.asObjList(): List<JsonObject> {
    if (this == null) return emptyList()
    return when (this) {
        is JsonArray -> mapNotNull { runCatching { it.jsonObject }.getOrNull() }
        is JsonObject -> {
            val data = this["data"]
            if (data is JsonArray) data.mapNotNull { runCatching { it.jsonObject }.getOrNull() }
            else emptyList()
        }
        else -> emptyList()
    }
}

fun JsonPrimitive?.text(): String = this?.contentOrNull.orEmpty()
