package com.example.myapplicationimat3911cw.ui.customer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.OrderHistoryAdapter
import com.example.myapplicationimat3911cw.dao.OrderDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.SessionManager

class OrderHistoryActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DBHelper
    private lateinit var orderDAO: OrderDAO
    private lateinit var adapter: OrderHistoryAdapter
    private lateinit var recyclerViewOrderHistory: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        sessionManager = SessionManager(this)
        dbHelper = DBHelper(this)
        orderDAO = OrderDAO(dbHelper)

        // Initialize views
        recyclerViewOrderHistory = findViewById(R.id.recyclerViewOrderHistory)
        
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
        val orders = orderDAO.getOrdersByCustomer(customerId)

        adapter = OrderHistoryAdapter(orders, dbHelper)

        recyclerViewOrderHistory.layoutManager = LinearLayoutManager(this)
        recyclerViewOrderHistory.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
    }
}
