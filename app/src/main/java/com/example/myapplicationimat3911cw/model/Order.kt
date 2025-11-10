package com.example.myapplicationimat3911cw.model

/**
 * Data model for Order entity
 * Corresponds to TOrder table in database
 * OrderStatus can be: "Pending", "Preparing", "Ready for Collection", "Collected", "Cancelled"
 */
data class Order(
    val orderId: Int = 0,                  // Auto-incremented
    val cusId: Int,                        // Customer who placed the order
    val orderDate: String,                 // ISO format: YYYY-MM-DD
    val orderTime: String,                 // ISO format: HH:MM:SS
    val orderStatus: String,               // "Pending", "Preparing", "Ready for Collection", "Collected", "Cancelled"
    val totalAmount: Double,
    val paymentId: Int? = null              // Payment associated with this order
)

