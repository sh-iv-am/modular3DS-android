package io.hyperswitch.modular_3ds.api

import android.app.Activity
import io.hyperswitch.modular_3ds.ThreeDSManager
import io.hyperswitch.modular_3ds.callbacks.AuthParametersCallback
import io.hyperswitch.modular_3ds.callbacks.ChallengeCallback
import io.hyperswitch.modular_3ds.models.ChallengeWindowSize
import io.hyperswitch.modular_3ds.models.ThreeDSError
import io.hyperswitch.modular_3ds.models.ChallengeParameters

/**
 * Unified transaction for 3DS authentication
 */
class ThreeDSTransaction internal constructor(
    private val transactionId: String,
    private val threeDSManager: ThreeDSManager
) {
    
    /**
     * Get authentication request parameters
     */
    fun getAuthenticationRequestParameters(callback: (AuthenticationRequestParameters?) -> Unit) {
        threeDSManager.getAuthenticationRequestParameters(transactionId, object : AuthParametersCallback {
            override fun onAuthParametersSuccess(parameters: io.hyperswitch.modular_3ds.models.AuthenticationParameters) {
                val unifiedParams = AuthenticationRequestParameters(
                    sdkTransactionID = parameters.sdkTransactionId,
                    sdkAppID = parameters.sdkAppId,
                    sdkReferenceNumber = parameters.sdkReferenceNumber,
                    sdkEphemeralPublicKey = parameters.sdkEphemeralPublicKey,
                    deviceData = parameters.deviceData
                )
                callback(unifiedParams)
            }
            
            override fun onAuthParametersFailure(error: ThreeDSError) {
                callback(null)
            }
        })
    }
    
    /**
     * Perform challenge flow
     */
    fun doChallenge(
        activity: Activity,
        challengeParameters: ChallengeParameters,
        challengeStatusReceiver: ChallengeStatusReceiver,
        timeout: Int
    ) {
        // Use the challenge parameters directly since we now have a unified model
        val internalChallengeParams = challengeParameters
        
        // Convert unified challenge status receiver to internal format
        val internalCallback = object : ChallengeCallback {
            override fun onChallengeSuccess(result: io.hyperswitch.modular_3ds.models.ChallengeResult) {
                challengeStatusReceiver.completed(CompletionEvent(result.transactionId))
            }
            
            override fun onChallengeCancelled() {
                challengeStatusReceiver.cancelled()
            }
            
            override fun onChallengeFailure(error: ThreeDSError) {
                when (error.code) {
                    "CHALLENGE_TIMEOUT" -> challengeStatusReceiver.timedout()
                    "PROTOCOL_ERROR" -> challengeStatusReceiver.protocolError(
                        ProtocolErrorEvent(ErrorMessage(error.message))
                    )
                    else -> challengeStatusReceiver.runtimeError(
                        RuntimeErrorEvent(error.message)
                    )
                }
            }
            
            override fun onChallengeTimeout() {
                challengeStatusReceiver.timedout()
            }
        }
        
        threeDSManager.doChallenge(internalChallengeParams, internalCallback)
    }
}
