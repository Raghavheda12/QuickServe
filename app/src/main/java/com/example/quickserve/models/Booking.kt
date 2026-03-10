package com.example.quickserve.models

import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.*

data class Booking(
    val id: String = System.currentTimeMillis().toString(),
    val serviceName: String,
    val serviceCategory: String = "",
    val servicePrice: String,
    val originalPrice: Double = 0.0,
    val discountApplied: Double = 0.0,
    val finalPrice: Double = 0.0,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val serviceAddress: String,
    val city: String = "",
    val pincode: String = "",
    val bookingDate: String = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date()),
    val preferredDate: String = "",
    val preferredTime: String = "",
    val status: BookingStatus = BookingStatus.PENDING,
    val duration: String = "Not specified",
    val serviceProviderName: String = "",
    val serviceProviderPhone: String = "",
    val specialInstructions: String = "",
    val paymentMethod: String = "Cash on Completion",
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val rating: Float = 0.0f,
    val review: String = "",
    val completionDate: String = "",
    val estimatedCost: String = ""
) {

    enum class BookingStatus {
        PENDING, CONFIRMED, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED, REFUNDED
    }

    enum class PaymentStatus {
        PENDING, PAID, FAILED, REFUNDED
    }

    /**
     * Convert Booking to Map for Excel export
     */
    fun toExcelMap(): Map<String, String> {
        return mapOf(
            "booking_id" to id,
            "service_name" to serviceName,
            "service_category" to serviceCategory,
            "service_price" to servicePrice,
            "final_price" to "₹$finalPrice",
            "discount_applied" to "₹$discountApplied",
            "customer_name" to customerName,
            "customer_email" to customerEmail,
            "customer_phone" to customerPhone,
            "service_address" to serviceAddress,
            "city" to city,
            "pincode" to pincode,
            "booking_date" to bookingDate,
            "preferred_date" to preferredDate,
            "preferred_time" to preferredTime,
            "booking_status" to status.name,
            "service_duration" to duration,
            "service_provider" to serviceProviderName,
            "provider_phone" to serviceProviderPhone,
            "payment_method" to paymentMethod,
            "payment_status" to paymentStatus.name,
            "customer_rating" to rating.toString(),
            "customer_review" to review,
            "completion_date" to completionDate,
            "estimated_cost" to estimatedCost
        )
    }

    /**
     * Get formatted price for display
     */
    fun getFormattedPrice(): String {
        return if (servicePrice.startsWith("₹")) servicePrice else "₹$servicePrice"
    }

    /**
     * Get formatted final price
     */
    fun getFormattedFinalPrice(): String {
        return if (finalPrice > 0) "₹$finalPrice" else getFormattedPrice()
    }

    /**
     * Get booking status color for UI
     */
    fun getStatusColor(): Int {
        return when (status) {
            BookingStatus.PENDING -> Color.parseColor("#FF9800")     // Orange
            BookingStatus.CONFIRMED -> Color.parseColor("#2196F3")   // Blue
            BookingStatus.ASSIGNED -> Color.parseColor("#9C27B0")    // Purple
            BookingStatus.IN_PROGRESS -> Color.parseColor("#FF5722") // Deep Orange
            BookingStatus.COMPLETED -> Color.parseColor("#4CAF50")   // Green
            BookingStatus.CANCELLED -> Color.parseColor("#F44336")   // Red
            BookingStatus.REFUNDED -> Color.parseColor("#607D8B")    // Blue Grey
        }
    }

    /**
     * Get payment status color for UI
     */
    fun getPaymentStatusColor(): Int {
        return when (paymentStatus) {
            PaymentStatus.PENDING -> Color.parseColor("#FF9800")   // Orange
            PaymentStatus.PAID -> Color.parseColor("#4CAF50")      // Green
            PaymentStatus.FAILED -> Color.parseColor("#F44336")    // Red
            PaymentStatus.REFUNDED -> Color.parseColor("#607D8B")  // Blue Grey
        }
    }

    /**
     * Check if booking is active (not cancelled or completed)
     */
    fun isActive(): Boolean {
        return status != BookingStatus.CANCELLED && status != BookingStatus.COMPLETED
    }

    /**
     * Check if booking can be cancelled
     */
    fun canBeCancelled(): Boolean {
        return status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED
    }

    /**
     * Check if booking can be rated
     */
    fun canBeRated(): Boolean {
        return status == BookingStatus.COMPLETED && rating == 0.0f
    }

    /**
     * Get booking age in days
     */
    fun getBookingAgeInDays(): Long {
        return try {
            val bookingDateTime = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).parse(bookingDate)
            val currentTime = Date()
            val diffInMillis = currentTime.time - (bookingDateTime?.time ?: 0)
            diffInMillis / (1000 * 60 * 60 * 24) // Convert to days
        } catch (e: Exception) {
            0L
        }
    }

    /**
     * Get estimated completion time
     */
    fun getEstimatedCompletionTime(): String {
        return when (serviceName.lowercase()) {
            "home cleaning" -> "2-3 hours"
            "plumbing" -> "1-2 hours"
            "electrical work" -> "1-3 hours"
            "ac repair" -> "2-4 hours"
            "gardening" -> "3-5 hours"
            "painting" -> "1-2 days"
            else -> duration
        }
    }

    /**
     * Get service priority level
     */
    fun getServicePriority(): String {
        return when {
            specialInstructions.contains("urgent", ignoreCase = true) -> "High"
            preferredTime.contains("morning", ignoreCase = true) -> "Medium"
            else -> "Normal"
        }
    }

    /**
     * Calculate total savings from discounts
     */
    fun getTotalSavings(): Double {
        return if (originalPrice > 0 && finalPrice > 0) {
            originalPrice - finalPrice
        } else 0.0
    }

    /**
     * Get booking analytics data
     */
    fun getAnalyticsData(): Map<String, Any> {
        return mapOf(
            "booking_id" to id,
            "service_name" to serviceName,
            "service_category" to serviceCategory,
            "booking_value" to (finalPrice.takeIf { it > 0 } ?: servicePrice.removePrefix("₹").toDoubleOrNull() ?: 0.0),
            "discount_applied" to discountApplied,
            "total_savings" to getTotalSavings(),
            "booking_status" to status.name,
            "payment_status" to paymentStatus.name,
            "customer_rating" to rating,
            "booking_age_days" to getBookingAgeInDays(),
            "service_priority" to getServicePriority(),
            "estimated_duration" to getEstimatedCompletionTime(),
            "has_special_instructions" to specialInstructions.isNotBlank(),
            "is_repeat_customer" to false, // This would be determined by external logic
            "city" to city,
            "payment_method" to paymentMethod
        )
    }

    companion object {
        /**
         * Create booking from order form data
         */
        fun fromOrderData(
            service: String,
            price: String,
            name: String,
            phone: String,
            address: String,
            email: String = ""
        ): Booking {
            return Booking(
                serviceName = service,
                servicePrice = price,
                customerName = name,
                customerPhone = phone,
                serviceAddress = address,
                customerEmail = email,
                serviceCategory = getServiceCategory(service)
            )
        }

        /**
         * Get service category from service name
         */
        private fun getServiceCategory(serviceName: String): String {
            return when (serviceName.lowercase()) {
                "home cleaning" -> "Cleaning"
                "plumbing" -> "Maintenance"
                "electrical work" -> "Maintenance"
                "ac repair", "ac servicing" -> "Appliance"
                "gardening" -> "Outdoor"
                "painting" -> "Home Improvement"
                else -> "General"
            }
        }

        /**
         * Create empty booking template
         */
        fun createEmpty(): Booking {
            return Booking(
                serviceName = "",
                servicePrice = "",
                customerName = "",
                customerPhone = "",
                serviceAddress = "",
                customerEmail = ""
            )
        }
    }
}
