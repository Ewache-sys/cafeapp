package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Payment

class PaymentDAO(private val dbHelper: DBHelper) {
    private val tableName = "TPayment"
    private val columnId = "PaymentId"
    private val columnOrderId = "OrderId"
    private val columnType = "PaymentType"
    private val columnAmount = "Amount"
    private val columnDate = "PaymentDate"
    private val columnTime = "PaymentTime"
    private val columnStatus = "PaymentStatus"

    fun insertPayment(payment: Payment): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnOrderId, payment.orderId)
            put(columnType, payment.paymentType)
            put(columnAmount, payment.amount)
            put(columnDate, payment.paymentDate)
            put(columnTime, payment.paymentTime)
            put(columnStatus, payment.paymentStatus)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getPaymentById(paymentId: Int): Payment? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnId = ?", arrayOf(paymentId.toString()), null, null, null)

        val payment = if (cursor.moveToFirst()) {
            Payment(
                paymentId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnOrderId)),
                paymentType = cursor.getString(cursor.getColumnIndexOrThrow(columnType)),
                amount = cursor.getDouble(cursor.getColumnIndexOrThrow(columnAmount)),
                paymentDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                paymentTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime)),
                paymentStatus = cursor.getString(cursor.getColumnIndexOrThrow(columnStatus))
            )
        } else null

        cursor.close()
        db.close()
        return payment
    }

    fun getPaymentByOrderId(orderId: Int): Payment? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnOrderId = ?", arrayOf(orderId.toString()), null, null, null)

        val payment = if (cursor.moveToFirst()) {
            Payment(
                paymentId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                orderId = cursor.getInt(cursor.getColumnIndexOrThrow(columnOrderId)),
                paymentType = cursor.getString(cursor.getColumnIndexOrThrow(columnType)),
                amount = cursor.getDouble(cursor.getColumnIndexOrThrow(columnAmount)),
                paymentDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                paymentTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime)),
                paymentStatus = cursor.getString(cursor.getColumnIndexOrThrow(columnStatus))
            )
        } else null

        cursor.close()
        db.close()
        return payment
    }

    fun updatePaymentStatus(paymentId: Int, status: String): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnStatus, status)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(paymentId.toString()))
        db.close()
        return result
    }
}

