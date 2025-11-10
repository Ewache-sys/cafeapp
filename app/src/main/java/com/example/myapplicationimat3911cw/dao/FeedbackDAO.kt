package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Feedback
import com.example.myapplicationimat3911cw.util.getIntOrNull
import com.example.myapplicationimat3911cw.util.getStringOrNull

class FeedbackDAO(private val dbHelper: DBHelper) {
    private val tableName = "TFeedback"
    private val columnId = "FeedbackId"
    private val columnCusId = "CusId"
    private val columnOrderId = "OrderId"
    private val columnProdId = "ProdId"
    private val columnRating = "Rating"
    private val columnText = "FeedbackText"
    private val columnDate = "FeedbackDate"
    private val columnTime = "FeedbackTime"

    fun insertFeedback(feedback: Feedback): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnCusId, feedback.cusId)
            put(columnOrderId, feedback.orderId)
            put(columnProdId, feedback.prodId)
            put(columnRating, feedback.rating)
            put(columnText, feedback.feedbackText)
            put(columnDate, feedback.feedbackDate)
            put(columnTime, feedback.feedbackTime)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getAllFeedback(): List<Feedback> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, null, null, null, null, "$columnDate DESC, $columnTime DESC")
        val feedbackList = mutableListOf<Feedback>()

        while (cursor.moveToNext()) {
            feedbackList.add(
                Feedback(
                    feedbackId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnCusId)),
                    orderId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnOrderId)),
                    prodId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnProdId)),
                    rating = cursor.getInt(cursor.getColumnIndexOrThrow(columnRating)),
                    feedbackText = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnText)),
                    feedbackDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    feedbackTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime))
                )
            )
        }

        cursor.close()
        db.close()
        return feedbackList
    }

    fun getFeedbackByCustomer(cusId: Int): List<Feedback> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnCusId = ?", arrayOf(cusId.toString()), null, null, "$columnDate DESC, $columnTime DESC")
        val feedbackList = mutableListOf<Feedback>()

        while (cursor.moveToNext()) {
            feedbackList.add(
                Feedback(
                    feedbackId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    cusId = cursor.getInt(cursor.getColumnIndexOrThrow(columnCusId)),
                    orderId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnOrderId)),
                    prodId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnProdId)),
                    rating = cursor.getInt(cursor.getColumnIndexOrThrow(columnRating)),
                    feedbackText = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnText)),
                    feedbackDate = cursor.getString(cursor.getColumnIndexOrThrow(columnDate)),
                    feedbackTime = cursor.getString(cursor.getColumnIndexOrThrow(columnTime))
                )
            )
        }

        cursor.close()
        db.close()
        return feedbackList
    }

    fun getAverageRating(): Double {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT AVG($columnRating) as avgRating FROM $tableName", null)
        var average = 0.0
        if (cursor.moveToFirst()) {
            average = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return average
    }

    fun getRatingSummaryForProduct(prodId: Int): Pair<Double, Int> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT AVG($columnRating) as avgRating, COUNT($columnRating) as ratingCount FROM $tableName WHERE $columnProdId = ?",
            arrayOf(prodId.toString())
        )

        var average = 0.0
        var count = 0

        if (cursor.moveToFirst()) {
            if (!cursor.isNull(0)) {
                average = cursor.getDouble(0)
            }
            if (!cursor.isNull(1)) {
                count = cursor.getInt(1)
            }
        }

        cursor.close()
        db.close()

        return Pair(average, count)
    }
}

