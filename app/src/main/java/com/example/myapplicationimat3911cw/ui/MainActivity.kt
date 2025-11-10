package com.example.myapplicationimat3911cw.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.ui.customer.CustomerMenuActivity
import com.example.myapplicationimat3911cw.ui.customer.CustomerRegisterActivity
import com.example.myapplicationimat3911cw.ui.admin.AdminDashboardActivity
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.button.MaterialButton

/**
 * Main Activity - Entry point of the application
 * Redirects to appropriate screen based on login status
 */
class MainActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvRegisterLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            redirectToAppropriateScreen()
            return
        }

        // Setup login buttons
        btnLogin = findViewById(R.id.btnLogin)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)

        btnLogin.setOnClickListener {
            startActivity(Intent(this, UnifiedLoginActivity::class.java))
        }

        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, CustomerRegisterActivity::class.java))
        }
    }

    private fun redirectToAppropriateScreen() {
        if (sessionManager.isAdmin()) {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
        } else {
            startActivity(Intent(this, CustomerMenuActivity::class.java))
        }
        finish()
    }
}

