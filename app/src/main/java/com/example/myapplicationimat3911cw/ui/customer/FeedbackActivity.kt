package com.example.myapplicationimat3911cw.ui.customer

import android.os.Bundle
import android.widget.Button
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.FeedbackDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Feedback
import com.example.myapplicationimat3911cw.util.DateUtils
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.textfield.TextInputEditText

class FeedbackActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DBHelper
    private lateinit var feedbackDAO: FeedbackDAO
    private lateinit var ratingBar: RatingBar
    private lateinit var etFeedbackText: TextInputEditText
    private lateinit var btnSubmitFeedback: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)

        sessionManager = SessionManager(this)
        dbHelper = DBHelper(this)
        feedbackDAO = FeedbackDAO(dbHelper)

        // Initialize views
        ratingBar = findViewById(R.id.ratingBar)
        etFeedbackText = findViewById(R.id.etFeedbackText)
        btnSubmitFeedback = findViewById(R.id.btnSubmitFeedback)
        
        // Setup toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        if (!sessionManager.isLoggedIn() || !sessionManager.isCustomer()) {
            finish()
            return
        }

        btnSubmitFeedback.setOnClickListener {
            submitFeedback()
        }
    }

    private fun submitFeedback() {
        val rating = ratingBar.rating.toInt()
        val feedbackText = etFeedbackText.text.toString().trim()

        if (rating == 0) {
            Toast.makeText(this, "Please provide a rating", Toast.LENGTH_SHORT).show()
            return
        }

        val customerId = sessionManager.getUserId()
        val feedback = Feedback(
            feedbackId = 0,
            cusId = customerId,
            orderId = null,
            prodId = null,
            rating = rating,
            feedbackText = feedbackText,
            feedbackDate = DateUtils.getCurrentDate(),
            feedbackTime = DateUtils.getCurrentTime()
        )

        val result = feedbackDAO.insertFeedback(feedback)

        if (result > 0) {
            Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show()
            etFeedbackText.setText("")
            ratingBar.rating = 0f
        } else {
            Toast.makeText(this, "Failed to submit feedback. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
