package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.OrderDetails

class OrderDetailsDAO(private val dbHelper: DBHelper) {
    private val tableName = "TOrderDetails"
    private val columnId = "OrderDetailsId"
    private val columnOrderId = "OrderId"
    private val columnProdId = "ProdId"
    private val columnQuantity = "Quantity"
    private val columnUnitPrice = "UnitPrice"
    private val columnSubtotal = "Subtotal"

    fun insertOrderDetails(orderDetails: OrderDetails): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnOrderId, orderDetails.orderId)
            put(columnProdId, orderDetails.prodId)
            put(columnQuantity, orderDetails.quantity)
            put(columnUnitPrice, orderDetails.unitPrice)
            put(columnSubtotal, orderDetails.subtotal)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getOrderDetailsByOrderId(orderId: Int): List<OrderDetails> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnOrderId = ?", arrayOf(orderId.toString()), null, null, null)
        val orderDetailsList = mutableListOf<OrderDetails>()

        while (cursor.moveToNext()) {
            orderDetailsList.add(
                OrderDetails(
                    orderDetailsId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnOrderId)),
                    prodId = cursor.getInt(cursor.getColumnIndexOrThrow(columnProdId)),
                    quantity = cursor.getInt(cursor.getColumnIndexOrThrow(columnQuantity)),
                    unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(columnUnitPrice)),
                    subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow(columnSubtotal))
                )
            )
        }

        cursor.close()
        db.close()
        return orderDetailsList
    }

    fun deleteOrderDetailsByOrderId(orderId: Int): Int {
        val db = dbHelper.writableDatabase
        val result = db.delete(tableName, "$columnOrderId = ?", arrayOf(orderId.toString()))
        db.close()
        return result
    }
}

