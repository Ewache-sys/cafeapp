package com.example.myapplicationimat3911cw.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.CartAdapter
import com.example.myapplicationimat3911cw.dao.*
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.CartManager
import com.example.myapplicationimat3911cw.util.DateUtils
import com.example.myapplicationimat3911cw.util.SessionManager

class CartActivity : AppCompatActivity() {
    private lateinit var cartManager: CartManager
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DBHelper
    private lateinit var orderDAO: OrderDAO
    private lateinit var orderDetailsDAO: OrderDetailsDAO
    private lateinit var paymentDAO: PaymentDAO
    private lateinit var productDAO: ProductDAO
    private lateinit var notificationDAO: NotificationDAO
    private lateinit var recyclerViewCart: RecyclerView
    private lateinit var tvTotalAmount: TextView
    private lateinit var tvSubtotal: TextView
    private lateinit var btnPlaceOrder: Button
    private lateinit var emptyCartView: LinearLayout
    private lateinit var cardCheckout: LinearLayout
    private lateinit var toolbar: Toolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        cartManager = CartManager(this)
        sessionManager = SessionManager(this)
        dbHelper = DBHelper(this)
        orderDAO = OrderDAO(dbHelper)
        orderDetailsDAO = OrderDetailsDAO(dbHelper)
        paymentDAO = PaymentDAO(dbHelper)
        productDAO = ProductDAO(dbHelper)
        notificationDAO = NotificationDAO(dbHelper)

        // Initialize views
        toolbar = findViewById(R.id.toolbar)
        recyclerViewCart = findViewById(R.id.recyclerViewCart)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder)
        emptyCartView = findViewById(R.id.emptyCartView)
        cardCheckout = findViewById(R.id.cardCheckout)

        if (!sessionManager.isLoggedIn() || !sessionManager.isCustomer()) {
            startActivity(Intent(this, CustomerLoginActivity::class.java))
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        updateTotal()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.shopping_cart)
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        val cartItems = cartManager.getCartItems()
        val adapter = CartAdapter(cartItems,
            onRemove = { item ->
                cartManager.removeFromCart(item.prodId)
                updateTotal()
                setupRecyclerView()
            },
            onQuantityChange = { item, quantity ->
                cartManager.updateQuantity(item.prodId, quantity)
                updateTotal()
                setupRecyclerView()
            }
        )

        recyclerViewCart.layoutManager = LinearLayoutManager(this)
        recyclerViewCart.adapter = adapter

        btnPlaceOrder.setOnClickListener {
            if (cartManager.isCartEmpty()) {
                Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show()
            } else {
                placeOrder()
            }
        }
    }

    private fun updateTotal() {
        val total = cartManager.getCartTotal()
        tvTotalAmount.text = "£${String.format("%.2f", total)}"
        tvSubtotal.text = "£${String.format("%.2f", total)}"

        if (cartManager.isCartEmpty()) {
            btnPlaceOrder.isEnabled = false
            emptyCartView.visibility = View.VISIBLE
            recyclerViewCart.visibility = View.GONE
            cardCheckout.visibility = View.GONE
        } else {
            btnPlaceOrder.isEnabled = true
            emptyCartView.visibility = View.GONE
            recyclerViewCart.visibility = View.VISIBLE
            cardCheckout.visibility = View.VISIBLE
        }
    }

    private fun placeOrder() {
        val customerId = sessionManager.getUserId()
        val cartItems = cartManager.getCartItems()
        val totalAmount = cartManager.getCartTotal()

        // Create order
        val order = com.example.myapplicationimat3911cw.model.Order(
            orderId = 0,
            cusId = customerId,
            orderDate = DateUtils.getCurrentDate(),
            orderTime = DateUtils.getCurrentTime(),
            orderStatus = "Pending",
            totalAmount = totalAmount,
            paymentId = null
        )

        val orderId = orderDAO.insertOrder(order).toInt()

        if (orderId > 0) {
            // Create order details
            for (cartItem in cartItems) {
                val orderDetails = com.example.myapplicationimat3911cw.model.OrderDetails(
                    orderDetailsId = 0,
                    orderId = orderId,
                    prodId = cartItem.prodId,
                    quantity = cartItem.quantity,
                    unitPrice = cartItem.price,
                    subtotal = cartItem.price * cartItem.quantity
                )
                orderDetailsDAO.insertOrderDetails(orderDetails)
            }

            // Create payment
            val payment = com.example.myapplicationimat3911cw.model.Payment(
                paymentId = 0,
                orderId = orderId,
                paymentType = "Cash", // Default payment type
                amount = totalAmount,
                paymentDate = DateUtils.getCurrentDate(),
                paymentTime = DateUtils.getCurrentTime(),
                paymentStatus = "Completed"
            )

            val paymentId = paymentDAO.insertPayment(payment).toInt()

            // Update order with payment ID
            orderDAO.updateOrderPaymentId(orderId, paymentId)

            // Create notification
            val notification = com.example.myapplicationimat3911cw.model.Notification(
                notificationId = 0,
                cusId = customerId,
                adminId = null,
                orderId = orderId,
                notificationTitle = "Order Placed",
                notificationMessage = "Your order #$orderId has been placed successfully!",
                notificationType = "Order Status",
                isRead = 0,
                notificationDate = DateUtils.getCurrentDate(),
                notificationTime = DateUtils.getCurrentTime()
            )
            notificationDAO.insertNotification(notification)

            // Clear cart
            cartManager.clearCart()

            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show()

            // Redirect to order confirmation
            val intent = Intent(this, OrderConfirmationActivity::class.java)
            intent.putExtra("ORDER_ID", orderId)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        } else {
            Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
