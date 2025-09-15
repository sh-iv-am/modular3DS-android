package io.hyperswitch.modular_3ds.api

import android.app.Activity
import android.content.Context
import io.hyperswitch.modular_3ds.ThreeDSManager
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.models.ThreeDSConfiguration
import io.hyperswitch.modular_3ds.models.ThreeDSError
import io.hyperswitch.modular_3ds.provider.ProviderRegistry

/**
 * Main entry point for unified 3DS authentication
 */
class ThreeDSAuthenticationSession(
    private val activity: Activity,
    private val publishKey: String
) {
    
    private val threeDSManager = ThreeDSManager.getInstance()
    
    /**
     * Initialize 3DS session
     */
    fun initThreeDsSession(
        authIntentClientSecret: String,
        configuration: AuthenticationConfiguration,
        callback: (AuthenticationResult) -> Unit
    ): ThreeDSSession? {
        
        // Convert unified configuration to internal configuration
        val internalConfig = ThreeDSConfiguration.Builder()
            .setEnvironment(configuration.environment)
            .setEnableLogging(true)
            .apply {
                configuration.uiCustomization?.let { setUiCustomization(it) }
            }
            .build()
        
        var session: ThreeDSSession? = null
        val semaphore = java.util.concurrent.Semaphore(0)
        
        threeDSManager.initialize(activity, internalConfig, object : InitializationCallback {
            override fun onInitializationSuccess() {
                // Initialize provider with context if needed
                val provider = threeDSManager.getCurrentProvider()
                if (provider == "trident") {
                    try {
                        // Get the current provider instance from ThreeDSManager
                        val currentProviderInstance = threeDSManager.getCurrentProviderInstance()
                        
                        // Use reflection to call initializeWithContext to avoid direct dependency
                        currentProviderInstance?.let { providerInstance ->
                            try {
                                val method = providerInstance.javaClass.getMethod("initializeWithContext", Context::class.java)
                                method.invoke(providerInstance, activity)
                            } catch (e: NoSuchMethodException) {
                                // Method doesn't exist, which is fine for non-Trident providers
                            }
                        }
                    } catch (e: Exception) {
                        callback(AuthenticationResult.Error("Failed to initialize provider with context: ${e.message}"))
                        semaphore.release()
                        return
                    }
                }
                
                session = ThreeDSSession(threeDSManager)
                callback(AuthenticationResult.Success)
                semaphore.release()
            }
            
            override fun onInitializationFailure(error: ThreeDSError) {
                callback(AuthenticationResult.Error(error.message))
                semaphore.release()
            }
        })
        
        // Wait for initialization to complete
        try {
            semaphore.acquire()
        } catch (e: InterruptedException) {
            return null
        }
        
        return session
    }
}
