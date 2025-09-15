package io.hyperswitch.modular_3ds

import android.content.Context
import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.callbacks.AuthParametersCallback
import io.hyperswitch.modular_3ds.callbacks.AuthenticationCallback
import io.hyperswitch.modular_3ds.callbacks.ChallengeCallback
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.callbacks.TransactionCallback
import io.hyperswitch.modular_3ds.models.*
import io.hyperswitch.modular_3ds.provider.ProviderFactory
import io.hyperswitch.modular_3ds.provider.ProviderRegistry
import io.hyperswitch.modular_3ds.provider.ThreeDSProvider

/**
 * Main entry point for the Modular 3DS library.
 * Provides a unified API for 3DS authentication across different providers.
 */
@Keep
class ThreeDSManager private constructor() {
    
    private var currentProvider: ThreeDSProvider? = null
    private var configuration: ThreeDSConfiguration? = null
    private var isInitialized = false
    
    companion object {
        @Volatile
        private var INSTANCE: ThreeDSManager? = null
        
        /**
         * Get the singleton instance of ThreeDSManager.
         */
        @Keep
        @JvmStatic
        fun getInstance(): ThreeDSManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThreeDSManager().also { INSTANCE = it }
            }
        }
        
        /**
         * Get list of available provider names.
         */
        @Keep
        @JvmStatic
        fun getAvailableProviders(): List<String> {
            return ProviderRegistry.getAvailableProviders()
                .filter { it.isAvailable() }
                .map { it.getProviderName() }
        }
        
        /**
         * Get detailed information about available providers.
         */
        @Keep
        @JvmStatic
        fun getProviderInfo(): List<ProviderInfo> {
            return ProviderRegistry.getAvailableProviders()
                .filter { it.isAvailable() }
                .map { factory ->
                    ProviderInfo(
                        name = factory.getProviderName(),
                        version = factory.getProviderVersion(),
                        priority = factory.getPriority(),
                        supportedFeatures = factory.getSupportedFeatures()
                    )
                }
        }
    }
    
    /**
     * Initialize the 3DS manager with the given configuration.
     * This will automatically select the best available provider.
     */
    @Keep
    fun initialize(
        context: Context,
        configuration: ThreeDSConfiguration,
        callback: InitializationCallback
    ) {
        try {
            this.configuration = configuration
            
            // Select provider based on configuration
            val provider = selectProvider(configuration)
            if (provider == null) {
                callback.onInitializationFailure(
                    ThreeDSError(
                        code = "NO_PROVIDER",
                        message = "No suitable 3DS provider found",
                        details = "Available providers: ${getAvailableProviders()}",
                        errorType = ErrorType.CONFIGURATION_ERROR
                    )
                )
                return
            }
            
            currentProvider = provider
            
            // Initialize the selected provider
            provider.initialize(configuration, object : InitializationCallback {
                override fun onInitializationSuccess() {
                    isInitialized = true
                    callback.onInitializationSuccess()
                }
                
                override fun onInitializationFailure(error: ThreeDSError) {
                    isInitialized = false
                    currentProvider = null
                    callback.onInitializationFailure(error)
                }
            })
            
        } catch (e: Exception) {
            callback.onInitializationFailure(
                ThreeDSError(
                    code = "INIT_EXCEPTION",
                    message = "Initialization failed with exception",
                    details = e.message,
                    errorType = ErrorType.INITIALIZATION_ERROR
                )
            )
        }
    }
    
    /**
     * Perform 3DS authentication for the given request.
     */
    @Keep
    fun authenticate(
        request: AuthenticationRequest,
        callback: AuthenticationCallback
    ) {
        val provider = currentProvider
        if (provider == null || !isInitialized) {
            callback.onAuthenticationFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "ThreeDSManager is not initialized",
                    details = "Call initialize() first",
                    errorType = ErrorType.CONFIGURATION_ERROR
                )
            )
            return
        }
        
        provider.authenticate(request, callback)
    }
    
    /**
     * Create a 3DS transaction.
     * This is the first step in the 3DS authentication flow.
     */
    @Keep
    fun createTransaction(
        request: TransactionRequest,
        callback: TransactionCallback
    ) {
        val provider = currentProvider
        if (provider == null || !isInitialized) {
            callback.onTransactionFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "ThreeDSManager is not initialized",
                    details = "Call initialize() first",
                    errorType = ErrorType.CONFIGURATION_ERROR
                )
            )
            return
        }
        
        provider.createTransaction(request, callback)
    }
    
    /**
     * Get authentication request parameters for the transaction.
     * These parameters are sent to the 3DS Server for authentication.
     */
    @Keep
    fun getAuthenticationRequestParameters(
        transactionId: String,
        callback: AuthParametersCallback
    ) {
        val provider = currentProvider
        if (provider == null || !isInitialized) {
            callback.onAuthParametersFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "ThreeDSManager is not initialized",
                    details = "Call initialize() first",
                    errorType = ErrorType.CONFIGURATION_ERROR
                )
            )
            return
        }
        
        provider.getAuthenticationRequestParameters(transactionId, callback)
    }
    
    /**
     * Handle challenge flow when required by the issuer.
     * This is the 4th core function in the 3DS flow.
     */
    @Keep
    fun doChallenge(
        parameters: ChallengeParameters,
        callback: ChallengeCallback
    ) {
        val provider = currentProvider
        if (provider == null || !isInitialized) {
            callback.onChallengeFailure(
                ThreeDSError(
                    code = "NOT_INITIALIZED",
                    message = "ThreeDSManager is not initialized",
                    details = "Call initialize() first",
                    errorType = ErrorType.CONFIGURATION_ERROR
                )
            )
            return
        }
        
        provider.doChallenge(parameters, callback)
    }
    
    /**
     * Handle challenge flow when required.
     * @deprecated Use doChallenge instead for consistency with 4 core functions pattern.
     */
    @Keep
    @Deprecated("Use doChallenge instead", ReplaceWith("doChallenge(parameters, callback)"))
    fun handleChallenge(
        parameters: ChallengeParameters,
        callback: ChallengeCallback
    ) {
        doChallenge(parameters, callback)
    }
    
    /**
     * Get the currently active provider name.
     */
    @Keep
    fun getCurrentProvider(): String? {
        return currentProvider?.getProviderName()
    }
    
    /**
     * Get the currently active provider instance.
     * This is used internally by the unified API for provider-specific operations.
     */
    @Keep
    fun getCurrentProviderInstance(): ThreeDSProvider? {
        return currentProvider
    }
    
    /**
     * Check if the manager is initialized and ready to use.
     */
    @Keep
    fun isInitialized(): Boolean {
        return isInitialized && currentProvider?.isInitialized() == true
    }
    
    /**
     * Clean up resources and reset the manager.
     */
    @Keep
    fun cleanup() {
        currentProvider?.cleanup()
        currentProvider = null
        configuration = null
        isInitialized = false
    }
    
    /**
     * Select the best provider based on configuration and availability.
     */
    private fun selectProvider(configuration: ThreeDSConfiguration): ThreeDSProvider? {
        val availableFactories = ProviderRegistry.getAvailableProviders()
            .filter { it.isAvailable() && it.supportsConfiguration(configuration) }
        
        if (availableFactories.isEmpty()) {
            return null
        }
        
        // If preferred provider is specified, try to use it
        configuration.preferredProvider?.let { preferredName ->
            availableFactories.find { it.getProviderName() == preferredName }
                ?.let { return it.createProvider() }
        }
        
        // Otherwise, select by priority
        return availableFactories
            .maxByOrNull { it.getPriority() }
            ?.createProvider()
    }
}

/**
 * Information about a 3DS provider.
 */
@Keep
data class ProviderInfo(
    @Keep val name: String,
    @Keep val version: String,
    @Keep val priority: Int,
    @Keep val supportedFeatures: List<String>
)
