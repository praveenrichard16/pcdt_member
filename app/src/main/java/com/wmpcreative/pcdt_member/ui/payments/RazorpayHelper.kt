package com.wmpcreative.pcdt_member.ui.payments

import android.app.Activity
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import com.wmpcreative.pcdt_member.data.api.RazorpayOrderDto
import org.json.JSONObject

/**
 * Handles Razorpay Checkout. Activity should implement [PaymentResultListener]
 * and forward callbacks into [onPaymentSuccess]/[onPaymentError].
 */
class RazorpayHelper(
    private val activity: Activity,
) {
    private var onSuccess: ((orderId: String, paymentId: String, signature: String) -> Unit)? = null
    private var onError: ((String) -> Unit)? = null
    private var pendingOrderId: String? = null

    fun pay(
        order: RazorpayOrderDto,
        onSuccess: (orderId: String, paymentId: String, signature: String) -> Unit,
        onError: (String) -> Unit,
    ) {
        this.onSuccess = onSuccess
        this.onError = onError
        pendingOrderId = order.orderId

        if (order.isSimulated) {
            onSuccess(
                order.orderId,
                order.demoPaymentId.orEmpty(),
                order.demoSignature.orEmpty(),
            )
            return
        }

        val checkout = Checkout()
        checkout.setKeyID(order.keyId)
        try {
            val options = JSONObject().apply {
                put("name", "PCDT NGO")
                put("description", "PCDT payment")
                put("currency", order.currency)
                put("amount", order.amount)
                put("order_id", order.orderId)
                put(
                    "prefill",
                    JSONObject().apply {
                        put("contact", order.memberPhone.orEmpty())
                        put("email", order.memberEmail.orEmpty())
                        put("name", order.memberName.orEmpty())
                    },
                )
            }
            checkout.open(activity, options)
        } catch (e: Exception) {
            onError(e.message ?: "Unable to open Razorpay")
        }
    }

    fun onPaymentSuccess(razorpayPaymentId: String?) {
        // Signature is validated server-side; older Checkout listener only returns payment id.
        onSuccess?.invoke(
            pendingOrderId.orEmpty(),
            razorpayPaymentId.orEmpty(),
            "",
        )
    }

    fun onPaymentError(code: Int, description: String?) {
        onError?.invoke(description ?: "Payment failed ($code)")
    }
}

/** Marker for activities that forward Razorpay results. */
interface PcdtPaymentListener : PaymentResultListener
