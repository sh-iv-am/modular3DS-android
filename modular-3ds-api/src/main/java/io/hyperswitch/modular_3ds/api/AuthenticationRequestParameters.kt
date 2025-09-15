package io.hyperswitch.modular_3ds.api

/**
 * Authentication request parameters for 3DS
 */
data class AuthenticationRequestParameters(
    val sdkTransactionID: String,
    val sdkAppID: String,
    val sdkReferenceNumber: String,
    val sdkEphemeralPublicKey: String?,
    val deviceData: String,
    val sdkMaxTimeout: Int = 5
)
