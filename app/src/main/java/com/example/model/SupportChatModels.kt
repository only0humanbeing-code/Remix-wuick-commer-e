package com.example.model

enum class SupportDepartment(val label: String, val tagline: String) {
    ORDER_DELIVERY("Order & Delivery", "Tracking, late or missing items"),
    PAYMENT_REFUND("Payment & Refund", "UPI, cards, wallet & refunds"),
    COMPLAINT("Complaint / Quality", "Damaged, wrong or expired item"),
    GENERAL("General Help", "Account, store hours & bulk B2B");

    companion object {
        fun fromName(name: String?): SupportDepartment =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: GENERAL
    }
}

enum class SupportTicketStatus(val label: String) {
    WAITING_STAFF("Waiting for staff"),
    CONNECTED("Connected"),
    RESOLVED("Resolved");

    companion object {
        fun fromName(name: String?): SupportTicketStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: WAITING_STAFF
    }
}

data class SupportStaffMember(
    val id: String,
    val name: String,
    val department: SupportDepartment,
    val roleLabel: String,
    val isOnline: Boolean
)

data class SupportMessage(
    val id: String,
    val senderType: String, // "customer", "staff", "system"
    val senderName: String,
    val text: String,
    val timestampMillis: Long
)

data class SupportTicket(
    val id: String,
    val userId: String,
    val customerName: String,
    val orderId: String?,
    val department: SupportDepartment,
    val status: SupportTicketStatus,
    val assignedStaffId: String?,
    val assignedStaffName: String?,
    val aiSummary: String,
    val messages: List<SupportMessage>,
    val rating: Int? = null,
    val ratingFeedback: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
