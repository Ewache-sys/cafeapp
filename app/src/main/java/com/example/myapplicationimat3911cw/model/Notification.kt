package com.example.myapplicationimat3911cw.model

/**
 * Data model for Notification entity
 * Corresponds to TNotification table in database
 * Notifications can be order status updates, promotions, or system messages
 */
data class Notification(
    val notificationId: Int = 0,          // Auto-incremented
    val cusId: Int? = null,                // Customer who receives notification (NULL if broadcast)
    val adminId: Int? = null,              // Admin who sent notification (NULL if system-generated)
    val orderId: Int? = null,              // Optional - notification about specific order
    val notificationTitle: String,
    val notificationMessage: String,
    val notificationType: String,          // "Order Status", "Promotion", "System"
    val isRead: Int = 0,                   // 1 = read, 0 = unread
    val notificationDate: String,         // ISO format: YYYY-MM-DD
    val notificationTime: String         // ISO format: HH:MM:SS
)

