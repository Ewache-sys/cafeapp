package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import com.example.myapplicationimat3911cw.model.Customer
import com.example.myapplicationimat3911cw.model.DBHelper

/**
 * Data Access Object for Customer operations Handles all database operations related to Customer
 * table
 */
class CustomerDAO(private val dbHelper: DBHelper) {

    private val tableName = "TCustomer"
    private val columnId = "CusId"
    private val columnFullName = "CusFullName"
    private val columnEmail = "CusEmail"
    private val columnPhoneNo = "CusPhoneNo"
    private val columnUserName = "CusUserName"
    private val columnPassword = "CusPassword"
    private val columnIsActive = "CusIsActive"

    /**
     * Insert a new customer
     * @param customer Customer object to insert
     * @return The ID of the newly inserted customer, or -1 if insertion failed
     */
    fun insertCustomer(customer: Customer): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")

        val values =
                ContentValues().apply {
                    put(columnFullName, customer.cusFullName)
                    put(columnEmail, customer.cusEmail)
                    put(columnPhoneNo, customer.cusPhoneNo)
                    put(columnUserName, customer.cusUserName)
                    put(columnPassword, customer.cusPassword)
                    put(columnIsActive, customer.cusIsActive)
                }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    /**
     * Get customer by ID
     * @param cusId Customer ID
     * @return Customer object or null if not found
     */
    fun getCustomerById(cusId: Int): Customer? {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        null,
                        "$columnId = ?",
                        arrayOf(cusId.toString()),
                        null,
                        null,
                        null
                )

        val customer =
                if (cursor.moveToFirst()) {
                    Customer(
                            cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                            cusFullName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                            cusEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                            cusPhoneNo =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                            cusUserName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                            cusPassword =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                            cusIsActive =
                                    cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
                    )
                } else {
                    null
                }

        cursor.close()
        db.close()
        return customer
    }

    /**
     * Get customer by username
     * @param userName Username to search for
     * @return Customer object or null if not found
     */
    fun getCustomerByUsername(userName: String): Customer? {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        null,
                        "$columnUserName = ?",
                        arrayOf(userName),
                        null,
                        null,
                        null
                )

        val customer =
                if (cursor.moveToFirst()) {
                    Customer(
                            cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                            cusFullName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                            cusEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                            cusPhoneNo =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                            cusUserName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                            cusPassword =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                            cusIsActive =
                                    cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
                    )
                } else {
                    null
                }

        cursor.close()
        db.close()
        return customer
    }

    /**
     * Authenticate customer (check username and password)
     * @param userName Username
     * @param password Password (plain text - will be hashed for comparison)
     * @return Customer object if authentication successful, null otherwise
     */
    fun authenticateCustomer(userName: String, hashedPassword: String): Customer? {
        val customer = getCustomerByUsername(userName)
        return if (customer != null &&
                        customer.cusPassword == hashedPassword &&
                        customer.cusIsActive == 1
        ) {
            customer
        } else {
            null
        }
    }

    /**
     * Get customer by email
     * @param email Email to search for
     * @return Customer object or null if not found
     */
    fun getCustomerByEmail(email: String): Customer? {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        null,
                        "$columnEmail = ?",
                        arrayOf(email),
                        null,
                        null,
                        null
                )

        val customer =
                if (cursor.moveToFirst()) {
                    Customer(
                            cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                            cusFullName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                            cusEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                            cusPhoneNo =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                            cusUserName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                            cusPassword =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                            cusIsActive =
                                    cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
                    )
                } else {
                    null
                }

        cursor.close()
        db.close()
        return customer
    }

    /**
     * Authenticate customer by email and password
     * @param email Email
     * @param hashedPassword Hashed password
     * @return Customer object if authentication successful, null otherwise
     */
    fun authenticateCustomerByEmail(email: String, hashedPassword: String): Customer? {
        val customer = getCustomerByEmail(email)
        return if (customer != null &&
                        customer.cusPassword == hashedPassword &&
                        customer.cusIsActive == 1
        ) {
            customer
        } else {
            null
        }
    }

    /**
     * Check if username already exists
     * @param userName Username to check
     * @return true if username exists, false otherwise
     */
    fun usernameExists(userName: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        arrayOf(columnId),
                        "$columnUserName = ?",
                        arrayOf(userName),
                        null,
                        null,
                        null
                )

        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Check if email already exists
     * @param email Email to check
     * @return true if email exists, false otherwise
     */
    fun emailExists(email: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        arrayOf(columnId),
                        "$columnEmail = ?",
                        arrayOf(email),
                        null,
                        null,
                        null
                )

        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Update customer information
     * @param customer Customer object with updated information
     * @return Number of rows affected
     */
    fun updateCustomer(customer: Customer): Int {
        val db = dbHelper.writableDatabase
        val values =
                ContentValues().apply {
                    put(columnFullName, customer.cusFullName)
                    put(columnEmail, customer.cusEmail)
                    put(columnPhoneNo, customer.cusPhoneNo)
                    put(columnUserName, customer.cusUserName)
                    put(columnPassword, customer.cusPassword)
                    put(columnIsActive, customer.cusIsActive)
                }

        val result =
                db.update(tableName, values, "$columnId = ?", arrayOf(customer.cusId.toString()))
        db.close()
        return result
    }

    /**
     * Delete customer (soft delete by setting isActive to 0)
     * @param cusId Customer ID
     * @return Number of rows affected
     */
    fun deleteCustomer(cusId: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply { put(columnIsActive, 0) }

        val result = db.update(tableName, values, "$columnId = ?", arrayOf(cusId.toString()))
        db.close()
        return result
    }

    /**
     * Get all active customers
     * @return List of active customers
     */
    fun getAllActiveCustomers(): List<Customer> {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        null,
                        "$columnIsActive = ?",
                        arrayOf("1"),
                        null,
                        null,
                        columnFullName
                )

        val customers = mutableListOf<Customer>()
        while (cursor.moveToNext()) {
            customers.add(
                    Customer(
                            cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                            cusFullName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                            cusEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                            cusPhoneNo =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                            cusUserName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                            cusPassword =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                            cusIsActive =
                                    cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
                    )
            )
        }

        cursor.close()
        db.close()
        return customers
    }

    /**
     * Get all customers (both active and inactive)
     * @return List of all customers
     */
    fun getAllCustomers(): List<Customer> {
        val db = dbHelper.readableDatabase
        val cursor =
                db.query(
                        tableName,
                        null,
                        null,
                        null,
                        null,
                        null,
                        columnFullName
                )

        val customers = mutableListOf<Customer>()
        while (cursor.moveToNext()) {
            customers.add(
                    Customer(
                            cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                            cusFullName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnFullName)),
                            cusEmail = cursor.getString(cursor.getColumnIndexOrThrow(columnEmail)),
                            cusPhoneNo =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPhoneNo)),
                            cusUserName =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnUserName)),
                            cusPassword =
                                    cursor.getString(cursor.getColumnIndexOrThrow(columnPassword)),
                            cusIsActive =
                                    cursor.getInt(cursor.getColumnIndexOrThrow(columnIsActive))
                    )
            )
        }

        cursor.close()
        db.close()
        return customers
    }
}
