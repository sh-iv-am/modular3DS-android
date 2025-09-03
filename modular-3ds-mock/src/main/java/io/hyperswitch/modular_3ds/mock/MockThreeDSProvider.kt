package io.hyperswitch.modular_3ds.mock

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.callbacks.AuthenticationCallback
import io.hyperswitch.modular_3ds.callbacks.ChallengeCallback
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.models.*
import io.hyperswitch.modular_3ds.provider.ThreeDSProvider
import kotlinx.coroutines.*

/**
 * Mock implementation of ThreeDSProvider for testing and development.
 * Simulates various 3DS flows without requiring actual 3DS SDK dependencies.
 */
@Keep
class MockThreeDSProvider : ThreeDSProvider {
    
    private var isInitialized = false
    private var configuration: ThreeDSConfiguration? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override fun initialize(
        configuration: ThreeDSConfiguration,
        callback: InitializationCallback
    ) {
        this.configuration = configuration
        
        // Simulate initialization delay
        scope.launch {
            delay(500)
            isInitialized = true
            callback.onInitializationSuccess()
        }
    }
    
    override fun isInitialized(): Boolean = isInitialized
    
    override fun getSDKVersion(): String = "Mock-1.0.0"
    
    override fun getProviderName(): String = "mock"
    
    override fun authenticate(
        request: AuthenticationRequest,
        callback: AuthenticationCallback
    ) {
        if (!isInitialized) {
            callback.onAuthenticationFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "Provider not initialized",
                    details = null,
                    errorType = ErrorType.PROVIDER_ERROR
                )
            )
            return
        }
        
        scope.launch {
            // Simulate network delay
            delay(1000)
            
            // Simulate different scenarios based on card number
            when {
                request.cardNumber.endsWith("0000") -> {
                    // Simulate frictionless success
                    callback.onAuthenticationSuccess(
                        AuthenticationResponse(
                            transactionId = request.transactionId,
                            status = AuthenticationStatus.Y,
                            authenticationValue = "mock_auth_value_${System.currentTimeMillis()}",
                            eci = "05",
                            cavv = "mock_cavv_value",
                            xid = "mock_xid_value",
                            dsTransactionId = "mock_ds_trans_id",
                            acsTransactionId = "mock_acs_trans_id",
                            threeDSServerTransactionId = "mock_3ds_server_trans_id",
                            messageVersion = request.messageVersion,
                            challengeRequired = false,
                            liabilityShift = true,
                            statusReason = "Frictionless authentication successful"
                        )
                    )
                }
                
                request.cardNumber.endsWith("1111") -> {
                    // Simulate challenge required
                    callback.onChallengeRequired()
                    // In real implementation, this would trigger challenge flow
                    delay(2000) // Simulate challenge completion
                    callback.onAuthenticationSuccess(
                        AuthenticationResponse(
                            transactionId = request.transactionId,
                            status = AuthenticationStatus.Y,
                            authenticationValue = "mock_challenge_auth_value_${System.currentTimeMillis()}",
                            eci = "05",
                            cavv = "mock_challenge_cavv_value",
                            xid = "mock_challenge_xid_value",
                            dsTransactionId = "mock_ds_trans_id",
                            acsTransactionId = "mock_acs_trans_id",
                            threeDSServerTransactionId = "mock_3ds_server_trans_id",
                            messageVersion = request.messageVersion,
                            challengeRequired = true,
                            liabilityShift = true,
                            statusReason = "Challenge authentication successful"
                        )
                    )
                }
                
                request.cardNumber.endsWith("9999") -> {
                    // Simulate authentication failure
                    callback.onAuthenticationFailure(
                        ThreeDSError(
                            code = "AUTH_FAILED",
                            message = "Authentication failed",
                            details = "Mock failure for testing",
                            errorType = ErrorType.AUTHENTICATION_ERROR
                        )
                    )
                }
                
                else -> {
                    // Default to attempted authentication
                    callback.onAuthenticationSuccess(
                        AuthenticationResponse(
                            transactionId = request.transactionId,
                            status = AuthenticationStatus.A,
                            authenticationValue = "mock_attempted_auth_value_${System.currentTimeMillis()}",
                            eci = "06",
                            cavv = null,
                            xid = "mock_attempted_xid_value",
                            dsTransactionId = "mock_ds_trans_id",
                            acsTransactionId = "mock_acs_trans_id",
                            threeDSServerTransactionId = "mock_3ds_server_trans_id",
                            messageVersion = request.messageVersion,
                            challengeRequired = false,
                            liabilityShift = false,
                            statusReason = "Authentication attempted"
                        )
                    )
                }
            }
        }
    }
    
    override fun handleChallenge(
        parameters: ChallengeParameters,
        callback: ChallengeCallback
    ) {
        if (!isInitialized) {
            callback.onChallengeFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "Provider not initialized",
                    details = null,
                    errorType = ErrorType.PROVIDER_ERROR
                )
            )
            return
        }
        
        scope.launch {
            // Simulate challenge UI presentation and completion
            delay(3000)
            
            callback.onChallengeSuccess(
                ChallengeResult(
                    transactionId = parameters.threeDSServerTransactionId,
                    status = AuthenticationStatus.Y,
                    authenticationValue = "mock_challenge_result_${System.currentTimeMillis()}",
                    eci = "05"
                )
            )
        }
    }
    
    override fun cleanup() {
        scope.cancel()
        isInitialized = false
        configuration = null
    }
    
    override fun supportsConfiguration(configuration: ThreeDSConfiguration): Boolean {
        // Mock provider supports all configurations
        return true
    }
}
