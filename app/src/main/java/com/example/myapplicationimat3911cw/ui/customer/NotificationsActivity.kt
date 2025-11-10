package com.example.myapplicationimat3911cw.ui.customer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.NotificationAdapter
import com.example.myapplicationimat3911cw.dao.NotificationDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.service.OrderStatusSimulator
import com.example.myapplicationimat3911cw.util.SessionManager

class NotificationsActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DBHelper
    private lateinit var notificationDAO: NotificationDAO
    private lateinit var recyclerViewNotifications: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        sessionManager = SessionManager(this)
        dbHelper = DBHelper(this)
        notificationDAO = NotificationDAO(dbHelper)

        // Initialize views
        recyclerViewNotifications = findViewById(R.id.recyclerViewNotifications)
        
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

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val customerId = sessionManager.getUserId()
        val notifications = notificationDAO.getNotificationsByCustomer(customerId)

        val adapter = NotificationAdapter(notifications) { notification ->
            if (notification.isRead == 0) {
                notificationDAO.markAsRead(notification.notificationId)
                setupRecyclerView() // Refresh
            }
        }

        recyclerViewNotifications.layoutManager = LinearLayoutManager(this)
        recyclerViewNotifications.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        // Start order status simulator for demo purposes
        OrderStatusSimulator.startSimulation(this, sessionManager.getUserId())
        setupRecyclerView()
    }
}
