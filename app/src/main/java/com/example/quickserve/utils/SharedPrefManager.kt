package com.example.quickserve.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPrefManager(context: Context) {

    private val sharedPref: SharedPreferences = context.getSharedPreferences("QuickServeData", Context.MODE_PRIVATE)
    private val excelSender = ExcelDataSender()

    /**
     * Save user login session and send to Excel
     */
    fun saveUserSession(email: String, name: String, phone: String) {
        with(sharedPref.edit()) {
            putString("current_user_email", email)
            putString("current_user_name", name)
            putString("current_user_phone", phone)
            putBoolean("is_logged_in", true)
            putLong("login_timestamp", System.currentTimeMillis())
            apply()
        }

        // Send session data to Excel
        val sessionData = mapOf(
            "user_email" to email,
            "user_name" to name,
            "session_type" to "LOGIN_SESSION",
            "device" to "Android"
        )
        excelSender.sendCustomData("USER_SESSION", sessionData)
    }

    /**
     * Save app analytics and send to Excel
     */
    fun trackAppUsage(action: String, details: String) {
        val currentUser = getCurrentUserEmail()

        // Save locally
        val usageCount = sharedPref.getInt("${action}_count", 0) + 1
        with(sharedPref.edit()) {
            putInt("${action}_count", usageCount)
            putLong("${action}_last_time", System.currentTimeMillis())
            apply()
        }

        // Send to Excel
        excelSender.sendAnalyticsData(action, details, currentUser)
    }

    /**
     * Save service booking data locally and send to Excel
     */
    fun saveBookingData(serviceName: String, price: String, customerName: String, phone: String, address: String) {
        val bookingId = System.currentTimeMillis().toString()

        // Save locally
        with(sharedPref.edit()) {
            putString("last_booking_id", bookingId)
            putString("last_booking_service", serviceName)
            putString("last_booking_price", price)
            putLong("last_booking_time", System.currentTimeMillis())
            apply()
        }

        // Send to Excel
        val bookingData = mapOf(
            "booking_id" to bookingId,
            "service" to serviceName,
            "price" to price,
            "customer" to customerName,
            "phone" to phone,
            "address" to address
        )
        excelSender.sendCustomData("SERVICE_BOOKING", bookingData)
    }

    /**
     * Get current logged in user
     */
    fun getCurrentUserEmail(): String {
        return sharedPref.getString("current_user_email", "Unknown") ?: "Unknown"
    }

    fun getCurrentUserName(): String {
        return sharedPref.getString("current_user_name", "User") ?: "User"
    }

    fun getCurrentUserPhone(): String {
        return sharedPref.getString("current_user_phone", "N/A") ?: "N/A"
    }

    fun isUserLoggedIn(): Boolean {
        return sharedPref.getBoolean("is_logged_in", false)
    }

    /**
     * Get app usage statistics for analytics
     */
    fun getUsageStats(): Map<String, Int> {
        return mapOf(
            "total_logins" to sharedPref.getInt("LOGIN_count", 0),
            "services_viewed" to sharedPref.getInt("SERVICE_VIEW_count", 0),
            "bookings_made" to sharedPref.getInt("BOOKING_count", 0),
            "profile_views" to sharedPref.getInt("PROFILE_VIEW_count", 0)
        )
    }

    /**
     * Clear user session
     */
    fun logout() {
        val currentUser = getCurrentUserEmail()

        with(sharedPref.edit()) {
            putBoolean("is_logged_in", false)
            remove("current_user_email")
            remove("current_user_name")
            remove("current_user_phone")
            apply()
        }

        // Track logout in Excel
        excelSender.sendAnalyticsData("USER_LOGOUT", "User logged out", currentUser)
    }
}
