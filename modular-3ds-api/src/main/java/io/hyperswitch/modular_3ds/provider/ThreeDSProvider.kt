package io.hyperswitch.modular_3ds.provider

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.callbacks.AuthenticationCallback
import io.hyperswitch.modular_3ds.callbacks.ChallengeCallback
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.models.AuthenticationRequest
import io.hyperswitch.modular_3ds.models.ChallengeParameters
import io.hyperswitch.modular_3ds.models.ThreeDSConfiguration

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
     * Handle challenge flow when required by the issuer.
     * This presents the challenge UI to the user.
     */
    @Keep
    fun handleChallenge(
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
