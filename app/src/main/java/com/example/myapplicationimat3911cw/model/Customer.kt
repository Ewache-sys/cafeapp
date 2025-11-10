package com.example.myapplicationimat3911cw.model

/**
 * Data model for Customer entity
 * Corresponds to TCustomer table in database
 */
data class Customer(
    val cusId: Int = 0,                    // Auto-incremented
    val cusFullName: String,
    val cusEmail: String,
    val cusPhoneNo: String,
    val cusUserName: String,
    val cusPassword: String,               // Should be hashed
    val cusIsActive: Int = 1               // 1 = active, 0 = inactive
)

