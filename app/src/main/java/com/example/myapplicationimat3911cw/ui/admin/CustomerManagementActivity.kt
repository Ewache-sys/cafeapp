package com.example.myapplicationimat3911cw.ui.admin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.CustomerManagementAdapter
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.SessionManager

class CustomerManagementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var customerDAO: CustomerDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var recyclerViewCustomers: RecyclerView
    private lateinit var tvCustomerCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_management)

        dbHelper = DBHelper(this)
        customerDAO = CustomerDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        recyclerViewCustomers = findViewById(R.id.recyclerViewCustomers)
        tvCustomerCount = findViewById(R.id.tvCustomerCount)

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

        loadCustomers()
    }

    private fun loadCustomers() {
        val customers = customerDAO.getAllCustomers()
        tvCustomerCount.text = customers.size.toString()

        val adapter = CustomerManagementAdapter(customers)
        recyclerViewCustomers.layoutManager = LinearLayoutManager(this)
        recyclerViewCustomers.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadCustomers()
    }
}

