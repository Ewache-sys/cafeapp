package com.example.myapplicationimat3911cw.model

/**
 * Data model for Admin entity
 * Corresponds to TAdmin table in database
 */
data class Admin(
    val adminId: Int = 0,                  // Auto-incremented
    val adminFullName: String,
    val adminEmail: String,
    val adminPhoneNo: String,
    val adminUserName: String,
    val adminPassword: String,             // Should be hashed
    val adminIsActive: Int = 1             // 1 = active, 0 = inactive
)

