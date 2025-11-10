package com.example.myapplicationimat3911cw.model

/**
 * Data model for Payment entity
 * Corresponds to TPayment table in database
 */
data class Payment(
    val paymentId: Int = 0,                // Auto-incremented
    val orderId: Int,                      // Order this payment is for
    val paymentType: String,               // "Cash", "Card", "Mobile Payment", etc.
    val amount: Double,
    val paymentDate: String,               // ISO format: YYYY-MM-DD
    val paymentTime: String,               // ISO format: HH:MM:SS
    val paymentStatus: String              // "Pending", "Completed", "Failed", "Refunded"
)

