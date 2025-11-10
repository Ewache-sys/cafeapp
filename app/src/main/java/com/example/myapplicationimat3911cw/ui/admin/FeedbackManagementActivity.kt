package com.example.myapplicationimat3911cw.ui.admin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.FeedbackManagementAdapter
import com.example.myapplicationimat3911cw.dao.FeedbackDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.SessionManager

class FeedbackManagementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var feedbackDAO: FeedbackDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: FeedbackManagementAdapter
    private lateinit var recyclerViewFeedback: RecyclerView
    private lateinit var tvAverageRating: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback_management)

        dbHelper = DBHelper(this)
        feedbackDAO = FeedbackDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        recyclerViewFeedback = findViewById(R.id.recyclerViewFeedback)
        tvAverageRating = findViewById(R.id.tvAverageRating)
        
        // Setup toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            finish()
            return
        }

        setupRecyclerView()
        updateAverageRating()
    }

    private fun setupRecyclerView() {
        val feedbackList = feedbackDAO.getAllFeedback()
        adapter = FeedbackManagementAdapter(feedbackList, dbHelper)

        recyclerViewFeedback.layoutManager = LinearLayoutManager(this)
        recyclerViewFeedback.adapter = adapter
    }

    private fun updateAverageRating() {
        val averageRating = feedbackDAO.getAverageRating()
        tvAverageRating.text = "${String.format("%.2f", averageRating)} / 5.0"
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
        updateAverageRating()
    }
}
