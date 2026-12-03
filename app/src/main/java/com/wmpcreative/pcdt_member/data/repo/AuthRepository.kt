package com.wmpcreative.pcdt_member.data.repo

import com.wmpcreative.pcdt_member.data.api.ApiException
import com.wmpcreative.pcdt_member.data.api.OtpSendData
import com.wmpcreative.pcdt_member.data.api.OtpVerifyRequest
import com.wmpcreative.pcdt_member.data.api.PcdtApi
import com.wmpcreative.pcdt_member.data.api.PhoneRequest
import com.wmpcreative.pcdt_member.data.api.SignupRequest
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.api.apiCall
import com.wmpcreative.pcdt_member.data.local.TokenStore

class AuthRepository(
    private val api: PcdtApi,
    private val tokenStore: TokenStore,
) {
    suspend fun hasSession(): Boolean = !tokenStore.getToken().isNullOrBlank()

    suspend fun signup(name: String, phone: String, email: String?): OtpSendData =
        apiCall { api.signup(SignupRequest(name = name, phone = phone, email = email)) }

    suspend fun sendOtp(phone: String): OtpSendData =
        apiCall { api.sendOtp(PhoneRequest(phone)) }

    suspend fun verifyOtp(phone: String, otp: String): UserDto {
        val data = apiCall { api.verifyOtp(OtpVerifyRequest(phone = phone, otp = otp)) }
        tokenStore.saveToken(data.token)
        return data.user
    }

    suspend fun me(): UserDto = apiCall { api.me() }

    suspend fun logout() {
        runCatching { api.logout() }
        tokenStore.clear()
    }

    suspend fun clearSession() = tokenStore.clear()
}
