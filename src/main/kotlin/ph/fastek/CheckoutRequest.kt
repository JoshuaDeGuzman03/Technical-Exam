package ph.fastek.dto

data class CheckoutRequest(
    val totalAmount: TotalAmount,
    val buyer: Buyer,
    val requestReferenceNumber: String,
    val redirectUrl: RedirectUrl
)

data class TotalAmount(
    val amount: Double,
    val currency: String
)

data class Buyer(
    val firstName: String,
    val lastName: String,
    val email: String
)

data class RedirectUrl(
    val success: String,
    val failure: String,
    val cancel: String
)
