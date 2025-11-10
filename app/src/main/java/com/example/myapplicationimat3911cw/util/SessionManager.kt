package com.example.myapplicationimat3911cw.util

import android.content.Context
import android.content.SharedPreferences

/**
 * Session Manager for managing user login sessions
 * Uses SharedPreferences to store session data
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val PREF_NAME = "CafeAppSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_ID = "userId"
        private const val KEY_USER_NAME = "userName"
        private const val KEY_USER_TYPE = "userType" // "customer" or "admin"
        private const val KEY_FULL_NAME = "fullName"
    }

    /**
     * Save customer session
     */
    fun saveCustomerSession(userId: Int, userName: String, fullName: String) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_NAME, userName)
        editor.putString(KEY_USER_TYPE, "customer")
        editor.putString(KEY_FULL_NAME, fullName)
        editor.apply()
    }

    /**
     * Save admin session
     */
    fun saveAdminSession(userId: Int, userName: String, fullName: String) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_NAME, userName)
        editor.putString(KEY_USER_TYPE, "admin")
        editor.putString(KEY_FULL_NAME, fullName)
        editor.apply()
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Get current user ID
     */
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    /**
     * Get current user name
     */
    fun getUserName(): String {
        return prefs.getString(KEY_USER_NAME, "") ?: ""
    }

    /**
     * Get current user type
     */
    fun getUserType(): String {
        return prefs.getString(KEY_USER_TYPE, "") ?: ""
    }

    /**
     * Get current user full name
     */
    fun getFullName(): String {
        return prefs.getString(KEY_FULL_NAME, "") ?: ""
    }

    /**
     * Check if current user is customer
     */
    fun isCustomer(): Boolean {
        return getUserType() == "customer"
    }

    /**
     * Check if current user is admin
     */
    fun isAdmin(): Boolean {
        return getUserType() == "admin"
    }

    /**
     * Logout user
     */
    fun logout() {
        editor.clear()
        editor.apply()
    }
}

