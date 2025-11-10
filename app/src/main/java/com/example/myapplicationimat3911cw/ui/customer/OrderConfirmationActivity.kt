package com.example.myapplicationimat3911cw.ui.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.OrderDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.SessionManager

class OrderConfirmationActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DBHelper
    private lateinit var orderDAO: OrderDAO
    private lateinit var tvOrderId: TextView
    private lateinit var tvOrderDate: TextView
    private lateinit var tvOrderStatus: TextView
    private lateinit var tvOrderTotal: TextView
    private lateinit var btnBackToMenu: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_confirmation)

        sessionManager = SessionManager(this)
        dbHelper = DBHelper(this)
        orderDAO = OrderDAO(dbHelper)

        // Initialize views
        tvOrderId = findViewById(R.id.tvOrderId)
        tvOrderDate = findViewById(R.id.tvOrderDate)
        tvOrderStatus = findViewById(R.id.tvOrderStatus)
        tvOrderTotal = findViewById(R.id.tvOrderTotal)
        btnBackToMenu = findViewById(R.id.btnBackToMenu)

        val orderId = intent.getIntExtra("ORDER_ID", -1)

        if (orderId > 0) {
            val order = orderDAO.getOrderById(orderId)
            if (order != null) {
                tvOrderId.text = "Order #$orderId"
                tvOrderDate.text = "Date: ${order.orderDate} ${order.orderTime}"
                tvOrderStatus.text = "Status: ${order.orderStatus}"
                tvOrderTotal.text = "Total: £${String.format("%.2f", order.totalAmount)}"
            }
        }

        btnBackToMenu.setOnClickListener {
            startActivity(Intent(this, CustomerMenuActivity::class.java))
            finish()
        }
    }
}
