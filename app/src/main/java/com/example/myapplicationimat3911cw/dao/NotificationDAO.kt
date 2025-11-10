package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Notification
import com.example.myapplicationimat3911cw.util.getIntOrNull

class NotificationDAO(private val dbHelper: DBHelper) {
    private val tableName = "TNotification"
    private val columnId = "NotificationId"
    private val columnCusId = "CusId"
    private val columnAdminId = "AdminId"
    private val columnOrderId = "OrderId"
    private val columnTitle = "NotificationTitle"
    private val columnMessage = "NotificationMessage"
    private val columnType = "NotificationType"
    private val columnIsRead = "IsRead"
    private val columnDate = "NotificationDate"
    private val columnTime = "NotificationTime"

    fun insertNotification(notification: Notification): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnCusId, notification.cusId)
            put(columnAdminId, notification.adminId)
            put(columnOrderId, notification.orderId)
            put(columnTitle, notification.notificationTitle)
            put(columnMessage, notification.notificationMessage)
            put(columnType, notification.notificationType)
            put(columnIsRead, notification.isRead)
            put(columnDate, notification.notificationDate)
            put(columnTime, notification.notificationTime)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getNotificationsByCustomer(cusId: Int): List<Notification> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnCusId = ?", arrayOf(cusId.toString()), null, null, "$columnDate DESC, $columnTime DESC")
        val notifications = mutableListOf<Notification>()

        while (cursor.moveToNext()) {
            notifications.add(
                Notification(
                    notificationId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnCusId)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId)),
                    orderId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnOrderId)),
                    notificationTitle = cursor.getString(cursor.getColumnIndexOrThrow(columnTitle)),
                    notificationMessage = cursor.getString(cursor.getColumnIndexOrThrow(columnMessage)),
                    notificationType = cursor.getString(cursor.getColumnIndexOrThrow(columnType)),
                    isRead = cursor.getInt(cursor.getColumnIndexOrThrow(columnIsRead)),
                    notificationDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    notificationTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime))
                )
            )
        }

        cursor.close()
        db.close()
        return notifications
    }

    fun getUnreadNotificationsByCustomer(cusId: Int): List<Notification> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnCusId = ? AND $columnIsRead = ?", arrayOf(cusId.toString(), "0"), null, null, "$columnDate DESC, $columnTime DESC")
        val notifications = mutableListOf<Notification>()

        while (cursor.moveToNext()) {
            notifications.add(
                Notification(
                    notificationId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnCusId)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId)),
                    orderId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnOrderId)),
                    notificationTitle = cursor.getString(cursor.getColumnIndexOrThrow(columnTitle)),
                    notificationMessage = cursor.getString(cursor.getColumnIndexOrThrow(columnMessage)),
                    notificationType = cursor.getString(cursor.getColumnIndexOrThrow(columnType)),
                    isRead = cursor.getInt(cursor.getColumnIndexOrThrow(columnIsRead)),
                    notificationDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    notificationTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime))
                )
            )
        }

        cursor.close()
        db.close()
        return notifications
    }

    fun markAsRead(notificationId: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnIsRead, 1)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(notificationId.toString()))
        db.close()
        return result
    }

    fun getAllNotifications(): List<Notification> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, null, null, null, null, "$columnDate DESC, $columnTime DESC")
        val notifications = mutableListOf<Notification>()

        while (cursor.moveToNext()) {
            notifications.add(
                Notification(
                    notificationId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnCusId)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId)),
                    orderId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnOrderId)),
                    notificationTitle = cursor.getString(cursor.getColumnIndexOrThrow(columnTitle)),
                    notificationMessage = cursor.getString(cursor.getColumnIndexOrThrow(columnMessage)),
                    notificationType = cursor.getString(cursor.getColumnIndexOrThrow(columnType)),
                    isRead = cursor.getInt(cursor.getColumnIndexOrThrow(columnIsRead)),
                    notificationDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    notificationTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime))
                )
            )
        }

        cursor.close()
        db.close()
        return notifications
    }
}

