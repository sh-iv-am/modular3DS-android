package io.hyperswitch.modular_3ds.models

import androidx.annotation.Keep

/**
 * Authentication request containing transaction details for 3DS authentication.
 * Based on EMVCo 3DS 2.x specifications.
 */
@Keep
data class AuthenticationRequest(
    @Keep val transactionId: String,
    @Keep val amount: String,
    @Keep val currency: String,
    @Keep val cardNumber: String,
    @Keep val expiryMonth: String,
    @Keep val expiryYear: String,
    @Keep val merchantName: String,
    @Keep val merchantCategoryCode: String,
    @Keep val acquirerBin: String,
    @Keep val acquirerMerchantId: String,
    @Keep val deviceData: DeviceData?,
    @Keep val billingAddress: Address?,
    @Keep val shippingAddress: Address?,
    @Keep val email: String?,
    @Keep val phoneNumber: String?,
    @Keep val challengeWindowSize: ChallengeWindowSize = ChallengeWindowSize.FULL_SCREEN,
    @Keep val messageVersion: String = "2.2.0"
)

/**
 * Device data for risk assessment.
 */
@Keep
data class DeviceData(
    @Keep val deviceId: String,
    @Keep val ipAddress: String,
    @Keep val userAgent: String,
    @Keep val acceptHeader: String,
    @Keep val language: String,
    @Keep val colorDepth: Int,
    @Keep val screenHeight: Int,
    @Keep val screenWidth: Int,
    @Keep val timeZone: String,
    @Keep val javaEnabled: Boolean,
    @Keep val javascriptEnabled: Boolean
)

/**
 * Address information for billing/shipping.
 */
@Keep
data class Address(
    @Keep val line1: String,
    @Keep val line2: String?,
    @Keep val line3: String?,
    @Keep val city: String,
    @Keep val state: String?,
    @Keep val postalCode: String,
    @Keep val countryCode: String
)

/**
 * Challenge window size options.
 */
@Keep
enum class ChallengeWindowSize {
    @Keep SMALL,      // 250x400
    @Keep MEDIUM,     // 390x400
    @Keep LARGE,      // 500x600
    @Keep EXTRA_LARGE, // 600x400
    @Keep FULL_SCREEN  // Full screen
}
