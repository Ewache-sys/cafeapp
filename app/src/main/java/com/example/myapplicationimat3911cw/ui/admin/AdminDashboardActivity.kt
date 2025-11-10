package com.example.myapplicationimat3911cw.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.card.MaterialCardView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.ui.customer.CustomerLoginActivity
import com.example.myapplicationimat3911cw.util.SessionManager

class AdminDashboardActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var cardManageProducts: MaterialCardView
    private lateinit var cardManageOrders: MaterialCardView
    private lateinit var cardViewFeedback: MaterialCardView
    private lateinit var cardSendNotification: MaterialCardView
    private lateinit var cardViewCustomers: MaterialCardView
    private lateinit var toolbar: Toolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        sessionManager = SessionManager(this)

        // Initialize views
        cardManageProducts = findViewById(R.id.cardManageProducts)
        cardManageOrders = findViewById(R.id.cardManageOrders)
        cardViewFeedback = findViewById(R.id.cardViewFeedback)
        cardSendNotification = findViewById(R.id.cardSendNotification)
        cardViewCustomers = findViewById(R.id.cardViewCustomers)
        toolbar = findViewById(R.id.toolbar)

        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            startActivity(Intent(this, AdminLoginActivity::class.java))
            finish()
            return
        }

        setupToolbar()
        setupCardAnimations()
        setupCardClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Admin Dashboard"
        supportActionBar?.subtitle = "Welcome, ${sessionManager.getFullName()}"
    }

    private fun setupCardAnimations() {
        val scaleIn = AnimationUtils.loadAnimation(this, R.anim.scale_in)
        
        // Stagger animations
        cardManageProducts.postDelayed({
            cardManageProducts.startAnimation(scaleIn)
        }, 100)
        
        cardManageOrders.postDelayed({
            cardManageOrders.startAnimation(scaleIn)
        }, 200)
        
        cardViewFeedback.postDelayed({
            cardViewFeedback.startAnimation(scaleIn)
        }, 300)
        
        cardSendNotification.postDelayed({
            cardSendNotification.startAnimation(scaleIn)
        }, 400)
        
        cardViewCustomers.postDelayed({
            cardViewCustomers.startAnimation(scaleIn)
        }, 500)
    }

    private fun setupCardClickListeners() {
        cardManageProducts.setOnClickListener {
            startActivity(Intent(this, ProductManagementActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        cardManageOrders.setOnClickListener {
            startActivity(Intent(this, OrderManagementActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        cardViewFeedback.setOnClickListener {
            startActivity(Intent(this, FeedbackManagementActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        cardSendNotification.setOnClickListener {
            startActivity(Intent(this, SendNotificationActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        cardViewCustomers.setOnClickListener {
            startActivity(Intent(this, CustomerManagementActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_admin, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                sessionManager.logout()
                startActivity(Intent(this, com.example.myapplicationimat3911cw.ui.UnifiedLoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
