package com.example.myapplicationimat3911cw.ui.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.PasswordHasher
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.textfield.TextInputEditText

class CustomerLoginActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var customerDAO: CustomerDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var btnRegister: TextView
    private lateinit var btnLogin: Button
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_login)

        dbHelper = DBHelper(this)
        customerDAO = CustomerDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        btnRegister = findViewById(R.id.btnRegister)
        btnLogin = findViewById(R.id.btnLogin)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)

        // If already logged in, redirect to menu
        if (sessionManager.isLoggedIn() && sessionManager.isCustomer()) {
            startActivity(Intent(this, CustomerMenuActivity::class.java))
            finish()
            return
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
        val email = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validation
        if (email.isEmpty()) {
            etUsername.error = "Email is required"
            etUsername.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etUsername.error = "Please enter a valid email"
            etUsername.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }

        // Authenticate user by email
        val hashedPassword = PasswordHasher.hashPassword(password)
        val customer = customerDAO.authenticateCustomerByEmail(email, hashedPassword)

        if (customer != null) {
            // Save session
            sessionManager.saveCustomerSession(
                customer.cusId,
                customer.cusUserName,
                customer.cusFullName
            )

            // Show success message
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

            // Redirect to menu
            startActivity(Intent(this, CustomerMenuActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
        }
    }
}
