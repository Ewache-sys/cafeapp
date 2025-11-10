package com.example.myapplicationimat3911cw.service

import android.content.Context
import com.example.myapplicationimat3911cw.dao.NotificationDAO
import com.example.myapplicationimat3911cw.dao.OrderDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Notification
import com.example.myapplicationimat3911cw.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Service to simulate order status updates
 * In production, this would be handled by backend and push notifications
 */
object OrderStatusSimulator {
    private var isSimulating = false

    fun startSimulation(context: Context, customerId: Int) {
        if (isSimulating) return

        isSimulating = true

        CoroutineScope(Dispatchers.IO).launch {
            val dbHelper = DBHelper(context)
            val orderDAO = OrderDAO(dbHelper)
            val notificationDAO = NotificationDAO(dbHelper)

            // Simulate order status updates
            val pendingOrders = orderDAO.getOrdersByCustomer(customerId)
                .filter { it.orderStatus == "Pending" }

            for (order in pendingOrders) {
                delay(5000) // Wait 5 seconds

                // Update to Preparing
                orderDAO.updateOrderStatus(order.orderId, "Preparing")
                createNotification(
                    context,
                    customerId,
                    order.orderId,
                    "Order Update",
                    "Your order #${order.orderId} is being prepared!"
                )

                delay(10000) // Wait 10 seconds

                // Update to Ready
                orderDAO.updateOrderStatus(order.orderId, "Ready")
                createNotification(
                    context,
                    customerId,
                    order.orderId,
                    "Order Ready",
                    "Your order #${order.orderId} is ready for pickup!"
                )
            }

            isSimulating = false
        }
    }

    private fun createNotification(
        context: Context,
        customerId: Int,
        orderId: Int,
        title: String,
        message: String
    ) {
        val dbHelper = DBHelper(context)
        val notificationDAO = NotificationDAO(dbHelper)

        val notification = Notification(
            notificationId = 0,
            cusId = customerId,
            adminId = null,
            orderId = orderId,
            notificationTitle = title,
            notificationMessage = message,
            notificationType = "Order Status",
            isRead = 0,
            notificationDate = DateUtils.getCurrentDate(),
            notificationTime = DateUtils.getCurrentTime()
        )

        notificationDAO.insertNotification(notification)
    }
}
