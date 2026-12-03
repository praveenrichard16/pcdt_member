package com.wmpcreative.pcdt_member.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class ApiEnvelope<T>(
    val data: T? = null,
    val message: String? = null,
    val errors: JsonObject? = null,
    val code: String? = null,
)

@Serializable
data class SignupRequest(
    val name: String,
    val phone: String,
    val email: String? = null,
)

@Serializable
data class PhoneRequest(val phone: String)

@Serializable
data class OtpVerifyRequest(
    val phone: String,
    val otp: String,
    @SerialName("device_name") val deviceName: String = "pcdt_member_android",
)

@Serializable
data class OtpSendData(
    val phone: String? = null,
    @SerialName("otp_required") val otpRequired: Boolean? = null,
    val demo: Boolean? = null,
    @SerialName("demo_otp") val demoOtp: String? = null,
    @SerialName("expires_minutes") val expiresMinutes: Int? = null,
)

@Serializable
data class AuthTokenData(
    val token: String,
    @SerialName("token_type") val tokenType: String? = null,
    val user: UserDto,
)

@Serializable
data class UserDto(
    val id: Int,
    val name: String,
    val role: String,
    val status: String,
    val email: String? = null,
    val phone: String? = null,
    @SerialName("member_code") val memberCode: String? = null,
    @SerialName("has_paid_registration") val hasPaidRegistration: Boolean = false,
    @SerialName("membership_application_url") val membershipApplicationUrl: String? = null,
    val profile: ProfileDto? = null,
)

@Serializable
data class ProfileDto(
    @SerialName("application_number") val applicationNumber: String? = null,
    @SerialName("membership_type") val membershipType: String? = null,
    @SerialName("kyc_status") val kycStatus: String? = null,
    @SerialName("kyc_remarks") val kycRemarks: String? = null,
    @SerialName("husband_or_father_name") val husbandOrFatherName: String? = null,
    val dob: String? = null,
    val gender: String? = null,
    @SerialName("education_qualification") val educationQualification: String? = null,
    @SerialName("marital_status") val maritalStatus: String? = null,
    val occupation: String? = null,
    @SerialName("address_line") val addressLine: String? = null,
    @SerialName("village_or_ward") val villageOrWard: String? = null,
    @SerialName("taluk_or_block") val talukOrBlock: String? = null,
    val district: String? = null,
    val state: String? = null,
    val pincode: String? = null,
    @SerialName("monthly_family_income") val monthlyFamilyIncome: String? = null,
    @SerialName("ration_card_number") val rationCardNumber: String? = null,
    @SerialName("bank_account_name") val bankAccountName: String? = null,
    @SerialName("bank_account_number") val bankAccountNumber: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("ifsc_code") val ifscCode: String? = null,
    @SerialName("nominee_name") val nomineeName: String? = null,
    @SerialName("nominee_relation") val nomineeRelation: String? = null,
    @SerialName("nominee_phone") val nomineePhone: String? = null,
    @SerialName("interested_schemes") val interestedSchemes: List<String> = emptyList(),
    @SerialName("attached_documents") val attachedDocuments: List<String> = emptyList(),
    @SerialName("declaration_place") val declarationPlace: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("aadhaar_masked") val aadhaarMasked: String? = null,
    @SerialName("has_photo") val hasPhoto: Boolean = false,
)

@Serializable
data class RazorpayOrderDto(
    @SerialName("order_id") val orderId: String,
    val amount: Long,
    @SerialName("amount_formatted") val amountFormatted: String? = null,
    val currency: String = "INR",
    @SerialName("key_id") val keyId: String? = null,
    @SerialName("is_simulated") val isSimulated: Boolean = false,
    @SerialName("member_name") val memberName: String? = null,
    @SerialName("member_phone") val memberPhone: String? = null,
    @SerialName("member_email") val memberEmail: String? = null,
    @SerialName("demo_payment_id") val demoPaymentId: String? = null,
    @SerialName("demo_signature") val demoSignature: String? = null,
)

@Serializable
data class RazorpayVerifyRequest(
    @SerialName("razorpay_order_id") val orderId: String,
    @SerialName("razorpay_payment_id") val paymentId: String,
    @SerialName("razorpay_signature") val signature: String,
)

@Serializable
data class SavingsEnrollRequest(
    @SerialName("savings_plan_id") val savingsPlanId: Int,
    @SerialName("installment_amount") val installmentAmount: Double,
)

@Serializable
data class AmountRequest(val amount: Double)

@Serializable
data class LoanApplyRequest(
    @SerialName("loan_product_id") val loanProductId: Int,
    @SerialName("linked_savings_account_id") val linkedSavingsAccountId: Int? = null,
    @SerialName("applied_amount") val appliedAmount: Double,
    @SerialName("tenure_months") val tenureMonths: Int,
    @SerialName("purpose_category") val purposeCategory: String,
    @SerialName("purpose_details") val purposeDetails: String,
    @SerialName("guarantor_member_name") val guarantorMemberName: String,
    @SerialName("guarantor_phone") val guarantorPhone: String,
)

/** Flexible payload for dashboard / list responses. */
@Serializable
data class JsonMapPayload(
    val raw: JsonElement? = null,
)
