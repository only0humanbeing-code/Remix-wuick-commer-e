package com.example.data.repository

import kotlinx.coroutines.delay
import java.util.UUID

enum class PaymentMethodType(
    val id: String,
    val title: String,
    val subtitle: String,
    val supportsRazorpay: Boolean
) {
    UPI("upi", "UPI Apps (PhonePe, GPay, Paytm)", "Instant zero-fee UPI payment", true),
    CARD("card", "Credit / Debit Card", "Visa, Mastercard, RuPay", true),
    NET_BANKING("net_banking", "Net Banking", "HDFC, ICICI, SBI, Axis & 40+ banks", true),
    PAY_LATER("pay_later", "Buy Now & Pay Later", "ePayLater • SwitchPe B2B Credit", false),
    WALLET("wallet", "Metl quick Wallet", "Fast 1-tap wallet checkout", false),
    COD("cod", "Pay On Delivery / COD", "Pay cash or UPI at doorstep", false)
}

enum class DeliveryModeType(
    val id: String,
    val title: String,
    val subtitle: String
) {
    EXPRESS("express", "Express Delivery", "Instant doorstep dispatch in 10 mins"),
    STANDARD("standard", "Standard Delivery", "Choose convenient date & time slot"),
    SELF_PICKUP("self_pickup", "Self-Pickup", "Collect from Metl quick Hub • Zero handling fee")
}

data class CheckoutOrderSubmission(
    val deliveryMode: DeliveryModeType = DeliveryModeType.EXPRESS,
    val deliveryDateLabel: String = "Today",
    val deliveryTimeLabel: String = "In 10 mins",
    val pickupHubAddress: String = "Metl quick Wholesale Hub, Sector 1, Mini Bypass Rd, Gurgaon - 122506",
    val paymentMethod: PaymentMethodType = PaymentMethodType.UPI,
    val paymentSubLabel: String = "PhonePe UPI",
    val couponCode: String? = null,
    val couponDiscount: Double = 0.0,
    val walletRedeemAmount: Double = 0.0,
    val handlingFee: Double = 0.0,
    val shippingFee: Double? = null
)

/**
 * Ready-to-plug Razorpay order payload structure.
 * When integrating com.razorpay:checkout, map this payload into Checkout().open(activity, JSONObject).
 */
data class RazorpayOrderPayload(
    val merchantName: String = "Metl quick India Pvt Ltd",
    val currency: String = "INR",
    val amountPaise: Long,
    val orderReceipt: String,
    val customerPhone: String,
    val customerEmail: String,
    val methodType: PaymentMethodType
)

sealed interface PaymentResult {
    data class Success(val transactionRef: String, val gatewayName: String) : PaymentResult
    data class Failure(val reason: String) : PaymentResult
}

interface PaymentGateway {
    suspend fun processPayment(payload: RazorpayOrderPayload): PaymentResult
}

/**
 * Demo payment gateway that simulates gateway authorization cleanly.
 * Swap with RazorpayPaymentGateway once live merchant keys are configured.
 */
class DemoPaymentGateway : PaymentGateway {
    override suspend fun processPayment(payload: RazorpayOrderPayload): PaymentResult {
        delay(450)
        val prefix = when (payload.methodType) {
            PaymentMethodType.UPI -> "RZP_UPI"
            PaymentMethodType.CARD -> "RZP_CARD"
            PaymentMethodType.NET_BANKING -> "RZP_NB"
            PaymentMethodType.PAY_LATER -> "BNPL_CREDIT"
            PaymentMethodType.WALLET -> "QK_WALLET"
            PaymentMethodType.COD -> "POD_ORDER"
        }
        val ref = "${prefix}_${UUID.randomUUID().toString().take(8).uppercase()}"
        return PaymentResult.Success(
            transactionRef = ref,
            gatewayName = if (payload.methodType.supportsRazorpay) "Razorpay Gateway" else payload.methodType.title
        )
    }
}
