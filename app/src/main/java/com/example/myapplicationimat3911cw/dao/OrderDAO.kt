package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Order
import com.example.myapplicationimat3911cw.util.getIntOrNull

class OrderDAO(private val dbHelper: DBHelper) {
    private val tableName = "TOrder"
    private val columnId = "OrderId"
    private val columnCusId = "CusId"
    private val columnDate = "OrderDate"
    private val columnTime = "OrderTime"
    private val columnStatus = "OrderStatus"
    private val columnTotalAmount = "TotalAmount"
    private val columnPaymentId = "PaymentId"

    fun insertOrder(order: Order): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnCusId, order.cusId)
            put(columnDate, order.orderDate)
            put(columnTime, order.orderTime)
            put(columnStatus, order.orderStatus)
            put(columnTotalAmount, order.totalAmount)
            put(columnPaymentId, order.paymentId)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getOrderById(orderId: Int): Order? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnId = ?", arrayOf(orderId.toString()), null, null, null)

        val order = if (cursor.moveToFirst()) {
            Order(
                orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnCusId)),
                orderDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                orderTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime)),
                orderStatus = cursor.getString(cursor.getColumnIndexOrThrow(columnStatus)),
                totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(columnTotalAmount)),
                paymentId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnPaymentId))
            )
        } else null

        cursor.close()
        db.close()
        return order
    }

    fun getOrdersByCustomer(cusId: Int): List<Order> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnCusId = ?", arrayOf(cusId.toString()), null, null, "$columnDate DESC, $columnTime DESC")
        val orders = mutableListOf<Order>()

        while (cursor.moveToNext()) {
            orders.add(
                Order(
                    orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnCusId)),
                    orderDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    orderTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime)),
                    orderStatus = cursor.getString(cursor.getColumnIndexOrThrow(columnStatus)),
                    totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(columnTotalAmount)),
                    paymentId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnPaymentId))
                )
            )
        }

        cursor.close()
        db.close()
        return orders
    }

    fun getAllOrders(): List<Order> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, null, null, null, null, "$columnDate DESC, $columnTime DESC")
        val orders = mutableListOf<Order>()

        while (cursor.moveToNext()) {
            orders.add(
                Order(
                    orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnCusId)),
                    orderDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    orderTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime)),
                    orderStatus = cursor.getString(cursor.getColumnIndexOrThrow(columnStatus)),
                    totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(columnTotalAmount)),
                    paymentId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnPaymentId))
                )
            )
        }

        cursor.close()
        db.close()
        return orders
    }

    fun updateOrderStatus(orderId: Int, status: String): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnStatus, status)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(orderId.toString()))
        db.close()
        return result
    }

    fun updateOrderPaymentId(orderId: Int, paymentId: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnPaymentId, paymentId)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(orderId.toString()))
        db.close()
        return result
    }
}

