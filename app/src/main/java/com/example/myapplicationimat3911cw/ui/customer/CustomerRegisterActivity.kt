package com.example.myapplicationimat3911cw.ui.customer

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.model.Customer
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.PasswordHasher
import com.google.android.material.textfield.TextInputEditText

class CustomerRegisterActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var customerDAO: CustomerDAO
    private lateinit var btnRegister: Button
    private lateinit var tvLogin: TextView
    private lateinit var imgBack: ImageView
    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPhoneNo: TextInputEditText
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_register)

        dbHelper = DBHelper(this)
        customerDAO = CustomerDAO(dbHelper)

        // Initialize views
        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.tvLogin)
        imgBack = findViewById(R.id.imgBack)
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhoneNo = findViewById(R.id.etPhoneNo)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        btnRegister.setOnClickListener {
            performRegistration()
        }

        tvLogin.setOnClickListener {
            finish()
        }
        
        imgBack.setOnClickListener {
            finish()
        }
    }

    private fun performRegistration() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phoneNo = etPhoneNo.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Validation
        if (fullName.isEmpty()) {
            etFullName.error = "Full name is required"
            etFullName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Invalid email format"
            etEmail.requestFocus()
            return
        }

        if (phoneNo.isEmpty()) {
            etPhoneNo.error = "Phone number is required"
            etPhoneNo.requestFocus()
            return
        }

        if (username.isEmpty()) {
            etUsername.error = "Username is required"
            etUsername.requestFocus()
            return
        }

        if (username.length < 4) {
            etUsername.error = "Username must be at least 4 characters"
            etUsername.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }

        if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return
        }

        // Check if username already exists
        if (customerDAO.usernameExists(username)) {
            etUsername.error = "Username already exists"
            etUsername.requestFocus()
            return
        }

        // Check if email already exists
        if (customerDAO.emailExists(email)) {
            etEmail.error = "Email already exists"
            etEmail.requestFocus()
            return
        }

        // Create customer object
        val hashedPassword = PasswordHasher.hashPassword(password)
        val customer = Customer(
            cusId = 0,
            cusFullName = fullName,
            cusEmail = email,
            cusPhoneNo = phoneNo,
            cusUserName = username,
            cusPassword = hashedPassword,
            cusIsActive = 1
        )

        // Insert customer
        val result = customerDAO.insertCustomer(customer)

        if (result > 0) {
            Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
