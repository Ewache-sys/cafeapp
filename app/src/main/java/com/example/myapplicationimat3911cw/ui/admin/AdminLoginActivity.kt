package com.example.myapplicationimat3911cw.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.AdminDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.util.PasswordHasher
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.textfield.TextInputEditText

class AdminLoginActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var adminDAO: AdminDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var btnAdminLogin: Button
    private lateinit var imgBack: ImageView
    private lateinit var etAdminUsername: TextInputEditText
    private lateinit var etAdminPassword: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        dbHelper = DBHelper(this)
        adminDAO = AdminDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        btnAdminLogin = findViewById(R.id.btnAdminLogin)
        imgBack = findViewById(R.id.imgBack)
        etAdminUsername = findViewById(R.id.etAdminUsername)
        etAdminPassword = findViewById(R.id.etAdminPassword)

        // If already logged in as admin, redirect to dashboard
        if (sessionManager.isLoggedIn() && sessionManager.isAdmin()) {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
            finish()
            return
        }

        btnAdminLogin.setOnClickListener {
            performLogin()
        }

        imgBack.setOnClickListener {
            // Go back to main screen
            finish()
        }
    }

    private fun performLogin() {
        val username = etAdminUsername.text.toString().trim()
        val password = etAdminPassword.text.toString().trim()

        if (username.isEmpty()) {
            etAdminUsername.error = "Username is required"
            etAdminUsername.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etAdminPassword.error = "Password is required"
            etAdminPassword.requestFocus()
            return
        }

        val hashedPassword = PasswordHasher.hashPassword(password)
        val admin = adminDAO.authenticateAdmin(username, hashedPassword)

        if (admin != null) {
            sessionManager.saveAdminSession(
                admin.adminId,
                admin.adminUserName,
                admin.adminFullName
            )

            Toast.makeText(this, "Admin login successful!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, AdminDashboardActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
        }
    }
}
