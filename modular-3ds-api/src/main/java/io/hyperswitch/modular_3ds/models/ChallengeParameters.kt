package io.hyperswitch.modular_3ds.models

import androidx.annotation.Keep

/**
 * Parameters for challenge flow presentation.
 */
@Keep
data class ChallengeParameters(
    @Keep val threeDSServerTransactionId: String,
    @Keep val acsTransactionId: String,
    @Keep val acsReferenceNumber: String,
    @Keep val acsSignedContent: String,
    @Keep val challengeWindowSize: ChallengeWindowSize = ChallengeWindowSize.FULL_SCREEN,
    @Keep val timeout: Long = 30000L,
    @Keep val threeDSRequestorAppURL: String? = null,
    @Keep val transStatus: String
)

/**
 * Result of challenge flow completion.
 */
@Keep
data class ChallengeResult(
    @Keep val transactionId: String,
    @Keep val status: AuthenticationStatus,
    @Keep val authenticationValue: String?,
    @Keep val eci: String?,
    @Keep val timestamp: Long = System.currentTimeMillis()
)
