package com.example.myapplicationimat3911cw.model

/**
 * Data model for Feedback entity
 * Corresponds to TFeedback table in database
 * Feedback can be general, order-specific, or product-specific
 */
data class Feedback(
    val feedbackId: Int = 0,               // Auto-incremented
    val cusId: Int,                        // Customer who submitted feedback
    val orderId: Int? = null,              // Optional - feedback for specific order
    val prodId: Int? = null,               // Optional - feedback for specific product
    val rating: Int,                       // Rating value (1-5 stars)
    val feedbackText: String? = null,      // Written feedback comment
    val feedbackDate: String,              // ISO format: YYYY-MM-DD
    val feedbackTime: String              // ISO format: HH:MM:SS
)

