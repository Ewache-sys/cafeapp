package com.example.myapplicationimat3911cw.model

/**
 * Data model for OrderDetails entity
 * Corresponds to TOrderDetails table in database
 * Represents individual items within an order
 */
data class OrderDetails(
    val orderDetailsId: Int = 0,           // Auto-incremented
    val orderId: Int,                      // Order this item belongs to
    val prodId: Int,                       // Product being ordered
    val quantity: Int,
    val unitPrice: Double,                 // Price per unit at time of order
    val subtotal: Double                   // quantity × unitPrice
)

