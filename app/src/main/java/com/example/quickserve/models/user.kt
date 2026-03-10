package com.example.quickserve.models

import java.text.SimpleDateFormat
import java.util.*

data class User(
    val id: String = System.currentTimeMillis().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val password: String = "", // Don't store password for security
    val joinDate: String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()),
    val lastLoginDate: String = "",
    val totalBookings: Int = 0,
    val totalSpent: Double = 0.0,
    val isActive: Boolean = true,
    val preferredServices: List<String> = emptyList(),
    val address: String = "",
    val city: String = "",
    val profileImageUrl: String = ""
) {

    /**
     * Convert User to Map for Excel export
     */
    fun toExcelMap(): Map<String, String> {
        return mapOf(
            "user_id" to id,
            "full_name" to name,
            "email_address" to email,
            "phone_number" to phone,
            "join_date" to joinDate,
            "last_login" to lastLoginDate,
            "total_bookings" to totalBookings.toString(),
            "total_spent" to "₹$totalSpent",
            "account_status" to if (isActive) "Active" else "Inactive",
            "preferred_services" to preferredServices.joinToString(", "),
            "address" to address,
            "city" to city
        )
    }

    /**
     * Get user display name for UI
     */
    fun getDisplayName(): String {
        return if (name.isNotBlank()) name else email.substringBefore("@").replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
    }

    /**
     * Get formatted phone number
     */
    fun getFormattedPhone(): String {
        return if (phone.startsWith("+91")) phone else "+91-$phone"
    }

    /**
     * Check if user has complete profile
     */
    fun hasCompleteProfile(): Boolean {
        return name.isNotBlank() &&
                email.isNotBlank() &&
                phone.isNotBlank() &&
                address.isNotBlank()
    }

    /**
     * Get user loyalty level based on total bookings
     */
    fun getLoyaltyLevel(): String {
        return when {
            totalBookings >= 20 -> "Platinum"
            totalBookings >= 10 -> "Gold"
            totalBookings >= 5 -> "Silver"
            totalBookings >= 1 -> "Bronze"
            else -> "New User"
        }
    }

    /**
     * Get loyalty discount percentage
     */
    fun getLoyaltyDiscount(): Int {
        return when (getLoyaltyLevel()) {
            "Platinum" -> 15
            "Gold" -> 10
            "Silver" -> 5
            "Bronze" -> 2
            else -> 0
        }
    }

    /**
     * Calculate average spending per booking
     */
    fun getAverageSpending(): Double {
        return if (totalBookings > 0) totalSpent / totalBookings else 0.0
    }

    /**
     * Check if user is a frequent customer
     */
    fun isFrequentCustomer(): Boolean {
        return totalBookings >= 5
    }

    /**
     * Get user analytics summary
     */
    fun getAnalyticsSummary(): Map<String, Any> {
        return mapOf(
            "user_id" to id,
            "name" to name,
            "email" to email,
            "join_date" to joinDate,
            "total_bookings" to totalBookings,
            "total_spent" to totalSpent,
            "average_spending" to getAverageSpending(),
            "loyalty_level" to getLoyaltyLevel(),
            "loyalty_discount" to getLoyaltyDiscount(),
            "is_frequent_customer" to isFrequentCustomer(),
            "preferred_services_count" to preferredServices.size,
            "profile_completion" to hasCompleteProfile()
        )
    }

    companion object {
        /**
         * Create User from SharedPreferences data
         */
        fun fromSharedPrefs(email: String, name: String, phone: String): User {
            return User(
                name = name,
                email = email,
                phone = phone,
                joinDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )
        }

        /**
         * Create empty user template
         */
        fun createEmpty(): User {
            return User(
                name = "",
                email = "",
                phone = ""
            )
        }
    }
}
