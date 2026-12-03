package com.wmpcreative.pcdt_member.data.api

class ApiException(
    message: String,
    val statusCode: Int? = null,
    val code: String? = null,
) : Exception(message)
