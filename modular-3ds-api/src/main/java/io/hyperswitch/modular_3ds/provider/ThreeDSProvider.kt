package io.hyperswitch.modular_3ds.provider

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.callbacks.AuthParametersCallback
import io.hyperswitch.modular_3ds.callbacks.AuthenticationCallback
import io.hyperswitch.modular_3ds.callbacks.ChallengeCallback
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.callbacks.TransactionCallback
import io.hyperswitch.modular_3ds.models.AuthenticationRequest
import io.hyperswitch.modular_3ds.models.ChallengeParameters
import io.hyperswitch.modular_3ds.models.ThreeDSConfiguration
import io.hyperswitch.modular_3ds.models.TransactionRequest

/**
 * Core interface that all 3DS providers must implement.
 * This provides a unified API for different 3DS SDKs (Netcetera, Cardinal Commerce, etc.)
 * following EMVCo 3DS 2.x specifications.
 */
@Keep
interface ThreeDSProvider {
    
    /**
     * Initialize the 3DS provider with the given configuration.
     * This should be called before any other operations.
     */
    @Keep
    fun initialize(
        configuration: ThreeDSConfiguration,
        callback: InitializationCallback
    )
    
    /**
     * Check if the provider is properly initialized and ready to use.
     */
    @Keep
    fun isInitialized(): Boolean
    
    /**
     * Get the SDK version of the underlying 3DS implementation.
     */
    @Keep
    fun getSDKVersion(): String
    
    /**
     * Get the provider name (e.g., "netcetera", "cardinal").
     */
    @Keep
    fun getProviderName(): String
    
    /**
     * Perform 3DS authentication for the given request.
     * This handles both frictionless and challenge flows.
     */
    @Keep
    fun authenticate(
        request: AuthenticationRequest,
        callback: AuthenticationCallback
    )
    
    /**
     * Create a 3DS transaction.
     * This is the first step in the 3DS authentication flow.
     */
    @Keep
    fun createTransaction(
        request: TransactionRequest,
        callback: TransactionCallback
    )
    
    /**
     * Get authentication request parameters for the transaction.
     * These parameters are sent to the 3DS Server for authentication.
     */
    @Keep
    fun getAuthenticationRequestParameters(
        transactionId: String,
        callback: AuthParametersCallback
    )
    
    /**
     * Handle challenge flow when required by the issuer.
     * This presents the challenge UI to the user.
     * Renamed from handleChallenge to match the 4 core functions pattern.
     */
    @Keep
    fun doChallenge(
        parameters: ChallengeParameters,
        callback: ChallengeCallback
    )
    
    /**
     * Clean up resources and reset the provider state.
     */
    @Keep
    fun cleanup()
    
    /**
     * Check if the provider supports the given configuration.
     * Used for provider selection and validation.
     */
    @Keep
    fun supportsConfiguration(configuration: ThreeDSConfiguration): Boolean
}
