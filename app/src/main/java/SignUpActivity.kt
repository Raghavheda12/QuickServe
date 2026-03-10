package com.example.quickserve

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class SignUpActivity : AppCompatActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnSignUp.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show()
            } else if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            } else if (registerUser(name, email, phone, password)) {

                // Send COMPLETE signup details including password to your email
                sendCompleteSignupDetails(name, email, phone, password)

                // Send welcome email to user
                sendWelcomeEmailToUser(name, email)

                Toast.makeText(this, "Registration Successful! Check your email.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show()
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun registerUser(name: String, email: String, phone: String, password: String): Boolean {
        val sharedPref = getSharedPreferences("QuickServeUsers", MODE_PRIVATE)

        if (sharedPref.contains(email)) {
            return false
        }

        with(sharedPref.edit()) {
            putString(email, password)
            putString("${email}_name", name)
            putString("${email}_phone", phone)
            apply()
        }

        return true
    }

    private fun sendCompleteSignupDetails(name: String, email: String, phone: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                val currentDateTime = dateFormat.format(Date())

                // Send COMPLETE signup details including password to admin
                val adminJsonData = """
                    {
                        "type": "signup_admin_complete",
                        "user_name": "$name",
                        "user_email": "$email",
                        "user_phone": "$phone",
                        "user_password": "$password",
                        "registration_method": "Mobile App Signup",
                        "password_length": ${password.length},
                        "account_status": "Active",
                        "datetime": "$currentDateTime"
                    }
                """.trimIndent()

                val adminMediaType = "application/json; charset=utf-8".toMediaType()
                val adminBody = adminJsonData.toRequestBody(adminMediaType)

                val adminRequest = Request.Builder()
                    .url("https://script.google.com/macros/s/AKfycby27Luef3VRgYudhfvSVHgEm3XkplfYddaCYm62uXQHnB8ZekpAZyDV6XqNgxkPpqSdvw/exec")
                    .post(adminBody)
                    .build()

                client.newCall(adminRequest).execute()

            } catch (e: Exception) {
                println("Error sending signup details: ${e.message}")
            }
        }
    }

    private fun sendWelcomeEmailToUser(name: String, email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                val currentDateTime = dateFormat.format(Date())

                val userJsonData = """
                    {
                        "type": "welcome_user",
                        "user_name": "$name",
                        "user_email": "$email",
                        "datetime": "$currentDateTime"
                    }
                """.trimIndent()

                val userMediaType = "application/json; charset=utf-8".toMediaType()
                val userBody = userJsonData.toRequestBody(userMediaType)

                val userRequest = Request.Builder()
                    .url("https://script.google.com/macros/s/AKfycbw9PIPbyhjLNJsv3NX6vG5o8EDc6h8G7K92BOu_zS4eCuNr8DCdNQdCwgLm5AntBAZZ3A/exec")
                    .post(userBody)
                    .build()

                client.newCall(userRequest).execute()

            } catch (e: Exception) {
                println("Error sending welcome email: ${e.message}")
            }
        }
    }
}
