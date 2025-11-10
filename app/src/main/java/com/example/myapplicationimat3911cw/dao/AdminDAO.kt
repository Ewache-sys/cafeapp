package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.Admin
import com.example.myapplicationimat3911cw.model.DBHelper

class AdminDAO(private val dbHelper: DBHelper) {
    private val tableName = "TAdmin"
    private val columnId = "AdminId"
    private val columnFullName = "AdminFullName"
    private val columnEmail = "AdminEmail"
    private val columnPhoneNo = "AdminPhoneNo"
    private val columnUserName = "AdminUserName"
    private val columnPassword = "AdminPassword"
    private val columnIsActive = "AdminIsActive"

    fun insertAdmin(admin: Admin): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnFullName, admin.adminFullName)
            put(columnEmail, admin.adminEmail)
            put(columnPhoneNo, admin.adminPhoneNo)
            put(columnUserName, admin.adminUserName)
            put(columnPassword, admin.adminPassword)
            put(columnIsActive, admin.adminIsActive)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getAdminById(adminId: Int): Admin? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnId = ?", arrayOf(adminId.toString()), null, null, null)

        val admin = if (cursor.moveToFirst()) {
            Admin(
                adminId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                adminFullName = cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                adminEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                adminPhoneNo = cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                adminUserName = cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                adminPassword = cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                adminIsActive = cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
            )
        } else null

        cursor.close()
        db.close()
        return admin
    }

    fun getAdminByUsername(userName: String): Admin? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnUserName = ?", arrayOf(userName), null, null, null)

        val admin = if (cursor.moveToFirst()) {
            Admin(
                adminId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                adminFullName = cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                adminEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                adminPhoneNo = cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                adminUserName = cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                adminPassword = cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                adminIsActive = cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
            )
        } else null

        cursor.close()
        db.close()
        return admin
    }

    fun authenticateAdmin(userName: String, password: String): Admin? {
        val admin = getAdminByUsername(userName)
        return if (admin != null && admin.adminPassword == password && admin.adminIsActive == 1) admin else null
    }

    fun usernameExists(userName: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, arrayOf(columnId), "$columnUserName = ?", arrayOf(userName), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    fun updateAdmin(admin: Admin): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnFullName, admin.adminFullName)
            put(columnEmail, admin.adminEmail)
            put(columnPhoneNo, admin.adminPhoneNo)
            put(columnUserName, admin.adminUserName)
            put(columnPassword, admin.adminPassword)
            put(columnIsActive, admin.adminIsActive)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(admin.adminId.toString()))
        db.close()
        return result
    }
}

