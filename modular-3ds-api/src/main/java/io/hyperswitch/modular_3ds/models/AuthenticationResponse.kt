package io.hyperswitch.modular_3ds.models

import androidx.annotation.Keep

/**
 * Authentication response containing the result of 3DS authentication.
 * Based on EMVCo 3DS 2.x specifications.
 */
@Keep
data class AuthenticationResponse(
    @Keep val transactionId: String,
    @Keep val status: AuthenticationStatus,
    @Keep val authenticationValue: String?,
    @Keep val eci: String?,
    @Keep val cavv: String?,
    @Keep val xid: String?,
    @Keep val dsTransactionId: String?,
    @Keep val acsTransactionId: String?,
    @Keep val threeDSServerTransactionId: String?,
    @Keep val messageVersion: String,
    @Keep val challengeRequired: Boolean,
    @Keep val liabilityShift: Boolean,
    @Keep val statusReason: String?,
    @Keep val timestamp: Long = System.currentTimeMillis()
)

/**
 * 3DS authentication status values as per EMVCo specification.
 */
@Keep
enum class AuthenticationStatus {
    @Keep Y,  // Authentication successful
    @Keep N,  // Authentication failed
    @Keep A,  // Authentication attempted
    @Keep U,  // Authentication unavailable
    @Keep R,  // Authentication rejected
    @Keep C   // Challenge required
}
