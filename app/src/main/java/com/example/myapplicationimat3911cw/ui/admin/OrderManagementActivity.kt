package com.example.myapplicationimat3911cw.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.OrderManagementAdapter
import com.example.myapplicationimat3911cw.dao.OrderDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.SessionManager

class OrderManagementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var orderDAO: OrderDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OrderManagementAdapter
    private lateinit var recyclerViewOrders: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_management)

        dbHelper = DBHelper(this)
        orderDAO = OrderDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        recyclerViewOrders = findViewById(R.id.recyclerViewOrders)
        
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
    }

    private fun setupRecyclerView() {
        val orders = orderDAO.getAllOrders()
        adapter = OrderManagementAdapter(orders, dbHelper) { orderId, newStatus ->
            updateOrderStatus(orderId, newStatus)
        }

        recyclerViewOrders.layoutManager = LinearLayoutManager(this)
        recyclerViewOrders.adapter = adapter
    }

    private fun updateOrderStatus(orderId: Int, status: String) {
        val result = orderDAO.updateOrderStatus(orderId, status)
        if (result > 0) {
            Toast.makeText(this, "Order status updated", Toast.LENGTH_SHORT).show()
            setupRecyclerView()
        } else {
            Toast.makeText(this, "Failed to update order status", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
    }
}
