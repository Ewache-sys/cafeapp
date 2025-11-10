package com.example.myapplicationimat3911cw.ui

import  android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.ui.admin.AdminDashboardActivity
import com.example.myapplicationimat3911cw.ui.customer.CustomerMenuActivity
import com.example.myapplicationimat3911cw.ui.customer.CustomerRegisterActivity
import com.example.myapplicationimat3911cw.util.PasswordHasher
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.textfield.TextInputEditText

class UnifiedLoginActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var customerDAO: CustomerDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var btnRegister: TextView
    private lateinit var btnLogin: Button
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var imgBack: ImageView

    // Admin credentials
    private val ADMIN_EMAIL = "admin@cafe.com"
    private val ADMIN_PASSWORD = "admin123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unified_login)

        dbHelper = DBHelper(this)
        customerDAO = CustomerDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        btnRegister = findViewById(R.id.btnRegister)
        btnLogin = findViewById(R.id.btnLogin)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        imgBack = findViewById(R.id.imgBack)

        // If already logged in, redirect appropriately
        if (sessionManager.isLoggedIn()) {
            redirectToAppropriateScreen()
            return
        }

        // Back button
        imgBack.setOnClickListener {
            finish()
        }

        // Register button click
        btnRegister.setOnClickListener {
            startActivity(Intent(this, CustomerRegisterActivity::class.java))
        }

        // Login button click
        btnLogin.setOnClickListener {
            performLogin()
        }
    }

    private fun performLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validation
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Please enter a valid email"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }

        // Check if admin
        if (email == ADMIN_EMAIL && password == ADMIN_PASSWORD) {
            // Admin login
            sessionManager.saveAdminSession(1, "admin", "Administrator")
            Toast.makeText(this, "Welcome Administrator!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, AdminDashboardActivity::class.java))
            finish()
            return
        }

        // Try customer login
        val hashedPassword = PasswordHasher.hashPassword(password)
        val customer = customerDAO.authenticateCustomerByEmail(email, hashedPassword)

        if (customer != null) {
            // Customer login successful
            sessionManager.saveCustomerSession(
                customer.cusId,
                customer.cusUserName,
                customer.cusFullName
            )
            Toast.makeText(this, "Welcome ${customer.cusFullName}!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, CustomerMenuActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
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

