package com.example.quickserve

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

class OrderActivity : AppCompatActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order)

        val serviceName = intent.getStringExtra("service_name") ?: ""
        val servicePrice = intent.getStringExtra("service_price") ?: ""
        val serviceDuration = intent.getStringExtra("service_duration") ?: ""

        findViewById<TextView>(R.id.tvServiceName).text = serviceName
        findViewById<TextView>(R.id.tvServicePrice).text = servicePrice
        findViewById<TextView>(R.id.tvServiceDuration).text = "Duration: $serviceDuration"

        val btnPlaceOrder = findViewById<Button>(R.id.btnPlaceOrder)
        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etAddress = findViewById<EditText>(R.id.etAddress)

        btnPlaceOrder.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Submitting your booking...", Toast.LENGTH_SHORT).show()

                val userEmail = getUserEmail() // Retrieve logged-in user email from prefs

                // Send booking email to admin and user
                sendBookingEmails(serviceName, servicePrice, serviceDuration, name, phone, address, userEmail)

                Toast.makeText(this, "Booking submitted! Check your email for confirmation.", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Book Service"
    }

    private fun getUserEmail(): String {
        val sharedPrefs = getSharedPreferences("QuickServeUsers", MODE_PRIVATE)
        return sharedPrefs.getString("current_user_email", "") ?: ""
    }

    private fun sendBookingEmails(service: String, price: String, duration: String,
                                  name: String, phone: String, address: String, userEmail: String) {

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                val currentDateTime = dateFormat.format(Date())

                val jsonData = """
                    {
                        "service": "$service",
                        "price": "$price",
                        "duration": "$duration",
                        "name": "$name",
                        "phone": "$phone",
                        "address": "$address",
                        "customer_email": "$userEmail",
                        "datetime": "$currentDateTime"
                    }
                """.trimIndent()

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = jsonData.toRequestBody(mediaType)

                val request = Request.Builder()
                    .url("https://script.google.com/macros/s/AKfycbw9PIPbyhjLNJsv3NX6vG5o8EDc6h8G7K92BOu_zS4eCuNr8DCdNQdCwgLm5AntBAZZ3A/exec" +
                            "" +
                            "") // Use your actual Script URL here
                    .post(body)
                    .build()

                client.newCall(request).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        println("Booking email failed: ${e.message}")   
                    }

                    override fun onResponse(call: Call, response: Response) {
                        if (response.isSuccessful) {
                            println("✅ Booking emails sent successfully")
                        } else {
                            println("Booking email failed: ${response.code}")
                        }
                        response.close()
                    }
                })

            } catch (e: Exception) {
                println("Error: ${e.message}")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
