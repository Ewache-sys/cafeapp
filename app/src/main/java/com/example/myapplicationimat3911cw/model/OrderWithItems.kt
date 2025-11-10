package com.example.myapplicationimat3911cw.model

/**
 * Data class combining Order with its items and product details
 */
data class OrderWithItems(
    val order: Order,
    val items: List<OrderItemDetail>
)

/**
 * Data class for order item with product details
 */
data class OrderItemDetail(
    val orderDetails: OrderDetails,
    val product: Product
)

