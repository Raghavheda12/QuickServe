package com.example.quickserve.utils

import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.*

class ExcelDataSender {
    private val client = OkHttpClient()

    // Your Google Apps Script URL (replace with your deployed URL)
    private val SCRIPT_URL = "https://script.google.com/macros/s/AKfycbw9PIPbyhjLNJsv3NX6vG5o8EDc6h8G7K92BOu_zS4eCuNr8DCdNQdCwgLm5AntBAZZ3A/exec"
    /**
     * Send app analytics data to Excel
     * Use this for tracking app usage, service views, etc.
     */
    fun sendAnalyticsData(eventType: String, eventDetails: String, userEmail: String = "Unknown") {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentTime = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())

                val jsonData = """
                    {
                        "type": "analytics_data",
                        "event_type": "$eventType",
                        "event_details": "$eventDetails",
                        "user_email": "$userEmail",
                        "datetime": "$currentTime"
                    }
                """.trimIndent()

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = jsonData.toRequestBody(mediaType)

                val request = Request.Builder()
                    .url(SCRIPT_URL)
                    .post(body)
                    .build()

                client.newCall(request).execute()

                println("✅ Analytics data sent to Excel: $eventType")

            } catch (e: Exception) {
                println("❌ Error sending analytics to Excel: ${e.message}")
            }
        }
    }

    /**
     * Send custom business data to Excel
     * Use this for any additional data tracking
     */
    fun sendCustomData(dataType: String, data: Map<String, String>) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentTime = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())

                val jsonData = """
                    {
                        "type": "custom_data",
                        "data_type": "$dataType",
                        "data": ${mapToJsonString(data)},
                        "datetime": "$currentTime"
                    }
                """.trimIndent()

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = jsonData.toRequestBody(mediaType)

                val request = Request.Builder()
                    .url(SCRIPT_URL)
                    .post(body)
                    .build()

                client.newCall(request).execute()

                println("✅ Custom data sent to Excel: $dataType")

            } catch (e: Exception) {
                println("❌ Error sending custom data to Excel: ${e.message}")
            }
        }
    }

    private fun mapToJsonString(map: Map<String, String>): String {
        val jsonItems = map.map { "\"${it.key}\": \"${it.value}\"" }
        return "{${jsonItems.joinToString(", ")}}"
    }
}
