package com.wmpcreative.pcdt_member.data.api

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Streaming

interface PcdtApi {
    @POST("auth/member/signup")
    suspend fun signup(@Body body: SignupRequest): ApiEnvelope<OtpSendData>

    @POST("auth/member/otp/send")
    suspend fun sendOtp(@Body body: PhoneRequest): ApiEnvelope<OtpSendData>

    @POST("auth/member/otp/verify")
    suspend fun verifyOtp(@Body body: OtpVerifyRequest): ApiEnvelope<AuthTokenData>

    @GET("me")
    suspend fun me(): ApiEnvelope<UserDto>

    @POST("auth/logout")
    suspend fun logout(): ApiEnvelope<JsonElement?>

    @GET("member/dashboard")
    suspend fun dashboard(): ApiEnvelope<JsonObject>

    @GET("member/profile")
    suspend fun profile(): ApiEnvelope<JsonObject>

    @Multipart
    @POST("member/profile")
    suspend fun updateProfile(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part? = null,
        @Part aadhaar_doc: MultipartBody.Part? = null,
        @Part bank_doc: MultipartBody.Part? = null,
        @Part ration_card_doc: MultipartBody.Part? = null,
    ): ApiEnvelope<UserDto>

    @GET("member/registration")
    suspend fun registration(): ApiEnvelope<JsonObject>

    @POST("member/registration/razorpay-order")
    suspend fun registrationOrder(): ApiEnvelope<RazorpayOrderDto>

    @POST("member/registration/razorpay-verify")
    suspend fun registrationVerify(@Body body: RazorpayVerifyRequest): ApiEnvelope<JsonObject>

    @Multipart
    @POST("member/registration/manual")
    suspend fun registrationManual(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part proof_image: MultipartBody.Part? = null,
    ): ApiEnvelope<JsonObject>

    @GET("member/savings")
    suspend fun savingsIndex(): ApiEnvelope<JsonObject>

    @POST("member/savings/enroll")
    suspend fun savingsEnroll(@Body body: SavingsEnrollRequest): ApiEnvelope<JsonObject>

    @GET("member/savings/{id}")
    suspend fun savingsShow(@Path("id") id: Int): ApiEnvelope<JsonObject>

    @POST("member/savings/{id}/razorpay-order")
    suspend fun savingsOrder(@Path("id") id: Int, @Body body: AmountRequest): ApiEnvelope<RazorpayOrderDto>

    @POST("member/savings/{id}/razorpay-verify")
    suspend fun savingsVerify(@Path("id") id: Int, @Body body: RazorpayVerifyRequest): ApiEnvelope<JsonObject>

    @Multipart
    @POST("member/savings/{id}/manual")
    suspend fun savingsManual(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part proof_image: MultipartBody.Part? = null,
    ): ApiEnvelope<JsonObject>

    @GET("member/loans")
    suspend fun loansIndex(): ApiEnvelope<JsonObject>

    @GET("member/loans/apply")
    suspend fun loanApplyForm(): ApiEnvelope<JsonObject>

    @POST("member/loans/apply")
    suspend fun loanApply(@Body body: LoanApplyRequest): ApiEnvelope<JsonObject>

    @GET("member/loans/{id}")
    suspend fun loanShow(@Path("id") id: Int): ApiEnvelope<JsonObject>

    @POST("member/loans/{loanId}/emi/{repaymentId}/razorpay-order")
    suspend fun emiOrder(
        @Path("loanId") loanId: Int,
        @Path("repaymentId") repaymentId: Int,
    ): ApiEnvelope<RazorpayOrderDto>

    @POST("member/loans/{loanId}/emi/razorpay-verify")
    suspend fun emiVerify(
        @Path("loanId") loanId: Int,
        @Body body: RazorpayVerifyRequest,
    ): ApiEnvelope<JsonObject>

    @Multipart
    @POST("member/loans/{loanId}/emi/{repaymentId}/manual")
    suspend fun emiManual(
        @Path("loanId") loanId: Int,
        @Path("repaymentId") repaymentId: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part proof_image: MultipartBody.Part? = null,
    ): ApiEnvelope<JsonObject>

    @Streaming
    @GET("documents/{type}/{id}")
    suspend fun document(
        @Path("type") type: String,
        @Path("id") id: Int,
    ): Response<ResponseBody>
}
