package com.wmpcreative.pcdt_member.data.repo

import android.content.Context
import android.net.Uri
import com.wmpcreative.pcdt_member.data.api.AmountRequest
import com.wmpcreative.pcdt_member.data.api.LoanApplyRequest
import com.wmpcreative.pcdt_member.data.api.PcdtApi
import com.wmpcreative.pcdt_member.data.api.RazorpayOrderDto
import com.wmpcreative.pcdt_member.data.api.RazorpayVerifyRequest
import com.wmpcreative.pcdt_member.data.api.SavingsEnrollRequest
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.api.apiCall
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class MemberRepository(
    private val api: PcdtApi,
    private val appContext: Context,
) {
    suspend fun dashboard(): JsonObject = apiCall { api.dashboard() }
    suspend fun profileBundle(): JsonObject = apiCall { api.profile() }

    suspend fun updateProfile(
        fields: Map<String, String>,
        photoUri: Uri?,
        aadhaarUri: Uri?,
        bankDocUri: Uri?,
        rationCardUri: Uri? = null,
    ): UserDto {
        val bodyFields = fields.mapValues { it.value.toPlainBody() }
        return apiCall {
            api.updateProfile(
                fields = bodyFields,
                photo = photoUri?.toPart("photo"),
                aadhaar_doc = aadhaarUri?.toPart("aadhaar_doc"),
                bank_doc = bankDocUri?.toPart("bank_doc"),
                ration_card_doc = rationCardUri?.toPart("ration_card_doc"),
            )
        }
    }

    suspend fun registration(): JsonObject = apiCall { api.registration() }
    suspend fun registrationOrder(): RazorpayOrderDto = apiCall { api.registrationOrder() }
    suspend fun registrationVerify(orderId: String, paymentId: String, signature: String): JsonObject =
        apiCall {
            api.registrationVerify(
                RazorpayVerifyRequest(orderId, paymentId, signature),
            )
        }

    suspend fun registrationManual(mode: String, utr: String, proofUri: Uri?): JsonObject {
        val fields = mapOf(
            "payment_mode" to mode.toPlainBody(),
            "manual_reference_utr" to utr.toPlainBody(),
        )
        return apiCall {
            api.registrationManual(fields, proofUri?.toPart("proof_image"))
        }
    }

    suspend fun savingsIndex(): JsonObject = apiCall { api.savingsIndex() }
    suspend fun savingsEnroll(planId: Int, amount: Double): JsonObject =
        apiCall { api.savingsEnroll(SavingsEnrollRequest(planId, amount)) }

    suspend fun savingsShow(id: Int): JsonObject = apiCall { api.savingsShow(id) }
    suspend fun savingsOrder(id: Int, amount: Double): RazorpayOrderDto =
        apiCall { api.savingsOrder(id, AmountRequest(amount)) }

    suspend fun savingsVerify(id: Int, orderId: String, paymentId: String, signature: String): JsonObject =
        apiCall { api.savingsVerify(id, RazorpayVerifyRequest(orderId, paymentId, signature)) }

    suspend fun loansIndex(): JsonObject = apiCall { api.loansIndex() }
    suspend fun loanApplyForm(): JsonObject = apiCall { api.loanApplyForm() }
    suspend fun loanApply(body: LoanApplyRequest): JsonObject = apiCall { api.loanApply(body) }
    suspend fun loanShow(id: Int): JsonObject = apiCall { api.loanShow(id) }
    suspend fun emiOrder(loanId: Int, repaymentId: Int): RazorpayOrderDto =
        apiCall { api.emiOrder(loanId, repaymentId) }

    suspend fun emiVerify(loanId: Int, orderId: String, paymentId: String, signature: String): JsonObject =
        apiCall { api.emiVerify(loanId, RazorpayVerifyRequest(orderId, paymentId, signature)) }

    suspend fun downloadDocument(type: String, id: Int): ByteArray {
        val response = api.document(type, id)
        if (!response.isSuccessful) {
            throw com.wmpcreative.pcdt_member.data.api.ApiException(
                "Download failed",
                statusCode = response.code(),
            )
        }
        return response.body()?.bytes() ?: ByteArray(0)
    }

    private fun String.toPlainBody(): RequestBody =
        toRequestBody("text/plain".toMediaTypeOrNull())

    private fun Uri.toPart(name: String): MultipartBody.Part {
        val file = uriToCacheFile(this, name)
        val body = file.readBytes().toRequestBody("application/octet-stream".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(name, file.name, body)
    }

    private fun uriToCacheFile(uri: Uri, prefix: String): File {
        val input = appContext.contentResolver.openInputStream(uri)
            ?: error("Cannot open file")
        val ext = appContext.contentResolver.getType(uri)?.substringAfter('/') ?: "bin"
        val file = File(appContext.cacheDir, "${prefix}_${System.currentTimeMillis()}.$ext")
        FileOutputStream(file).use { out -> input.copyTo(out) }
        input.close()
        return file
    }
}
