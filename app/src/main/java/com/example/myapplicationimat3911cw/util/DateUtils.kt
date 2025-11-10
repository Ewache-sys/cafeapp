package com.example.myapplicationimat3911cw.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Utility class for date and time operations
 * Provides methods to format dates and times in ISO format as required by database
 */
object DateUtils {
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val TIME_FORMAT = "HH:mm:ss"
    private const val DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss"

    private val dateFormatter = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
    private val timeFormatter = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
    private val dateTimeFormatter = SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault())

    /**
     * Get current date in ISO format (YYYY-MM-DD)
     */
    fun getCurrentDate(): String {
        return dateFormatter.format(Date())
    }

    /**
     * Get current time in ISO format (HH:MM:SS)
     */
    fun getCurrentTime(): String {
        return timeFormatter.format(Date())
    }

    /**
     * Get current date and time in ISO format
     */
    fun getCurrentDateTime(): String {
        return dateTimeFormatter.format(Date())
    }

    /**
     * Format a Date object to date string (YYYY-MM-DD)
     */
    fun formatDate(date: Date): String {
        return dateFormatter.format(date)
    }

    /**
     * Format a Date object to time string (HH:MM:SS)
     */
    fun formatTime(date: Date): String {
        return timeFormatter.format(date)
    }

    /**
     * Parse date string to Date object
     */
    fun parseDate(dateString: String): Date? {
        return try {
            dateFormatter.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parse time string to Date object (uses current date)
     */
    fun parseTime(timeString: String): Date? {
        return try {
            timeFormatter.parse(timeString)
        } catch (e: Exception) {
            null
        }
    }
}

