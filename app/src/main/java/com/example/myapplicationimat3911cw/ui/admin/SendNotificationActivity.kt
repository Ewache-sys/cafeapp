package com.example.myapplicationimat3911cw.ui.admin

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.dao.NotificationDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Notification
import com.example.myapplicationimat3911cw.util.DateUtils
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.textfield.TextInputEditText

class SendNotificationActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var notificationDAO: NotificationDAO
    private lateinit var customerDAO: CustomerDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var spinnerCustomer: Spinner
    private lateinit var etNotificationTitle: TextInputEditText
    private lateinit var etNotificationMessage: TextInputEditText
    private lateinit var btnSendNotification: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_send_notification)

        dbHelper = DBHelper(this)
        notificationDAO = NotificationDAO(dbHelper)
        customerDAO = CustomerDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        spinnerCustomer = findViewById(R.id.spinnerCustomer)
        etNotificationTitle = findViewById(R.id.etNotificationTitle)
        etNotificationMessage = findViewById(R.id.etNotificationMessage)
        btnSendNotification = findViewById(R.id.btnSendNotification)
        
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

        setupSpinner()
        
        btnSendNotification.setOnClickListener {
            sendNotification()
        }
    }

    private fun setupSpinner() {
        val customers = customerDAO.getAllActiveCustomers()
        val customerNames = customers.map { "${it.cusFullName} (${it.cusUserName})" }.toMutableList()
        customerNames.add(0, "All Customers (Broadcast)")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, customerNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCustomer.adapter = adapter
    }

    private fun sendNotification() {
        val title = etNotificationTitle.text.toString().trim()
        val message = etNotificationMessage.text.toString().trim()

        if (title.isEmpty()) {
            etNotificationTitle.error = "Title is required"
            etNotificationTitle.requestFocus()
            return
        }

        if (message.isEmpty()) {
            etNotificationMessage.error = "Message is required"
            etNotificationMessage.requestFocus()
            return
        }

        val selectedPosition = spinnerCustomer.selectedItemPosition
        val customers = customerDAO.getAllActiveCustomers()
        val adminId = sessionManager.getUserId()

        if (selectedPosition == 0) {
            // Broadcast to all customers
            for (customer in customers) {
                val notification = Notification(
                    notificationId = 0,
                    cusId = customer.cusId,
                    adminId = adminId,
                    orderId = null,
                    notificationTitle = title,
                    notificationMessage = message,
                    notificationType = "Promotion",
                    isRead = 0,
                    notificationDate = DateUtils.getCurrentDate(),
                    notificationTime = DateUtils.getCurrentTime()
                )
                notificationDAO.insertNotification(notification)
            }
            Toast.makeText(this, "Notification sent to all customers", Toast.LENGTH_SHORT).show()
        } else {
            // Send to selected customer
            val selectedCustomer = customers[selectedPosition - 1]
            val notification = Notification(
                notificationId = 0,
                cusId = selectedCustomer.cusId,
                adminId = adminId,
                orderId = null,
                notificationTitle = title,
                notificationMessage = message,
                notificationType = "Promotion",
                isRead = 0,
                notificationDate = DateUtils.getCurrentDate(),
                notificationTime = DateUtils.getCurrentTime()
            )
            notificationDAO.insertNotification(notification)
            Toast.makeText(this, "Notification sent to ${selectedCustomer.cusFullName}", Toast.LENGTH_SHORT).show()
        }

        etNotificationTitle.setText("")
        etNotificationMessage.setText("")
    }
}
