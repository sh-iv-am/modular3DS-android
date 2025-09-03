package io.hyperswitch.modular_3ds.models

import androidx.annotation.Keep

/**
 * Configuration class for 3DS operations.
 * Contains all necessary settings for EMVCo 3DS 2.x compliance.
 */
@Keep
data class ThreeDSConfiguration private constructor(
    @Keep val environment: ThreeDSEnvironment,
    @Keep val directoryServerId: String,
    @Keep val timeout: Long,
    @Keep val uiCustomization: UiCustomization?,
    @Keep val enableLogging: Boolean,
    @Keep val preferredProvider: String?
) {
    
    @Keep
    class Builder {
        private var environment: ThreeDSEnvironment = ThreeDSEnvironment.SANDBOX
        private var directoryServerId: String = ""
        private var timeout: Long = 30000L // 30 seconds default
        private var uiCustomization: UiCustomization? = null
        private var enableLogging: Boolean = false
        private var preferredProvider: String? = null
        
        @Keep
        fun setEnvironment(environment: ThreeDSEnvironment) = apply {
            this.environment = environment
        }
        
        @Keep
        fun setDirectoryServerId(directoryServerId: String) = apply {
            this.directoryServerId = directoryServerId
        }
        
        @Keep
        fun setTimeout(timeout: Long) = apply {
            this.timeout = timeout
        }
        
        @Keep
        fun setUiCustomization(uiCustomization: UiCustomization) = apply {
            this.uiCustomization = uiCustomization
        }
        
        @Keep
        fun setEnableLogging(enableLogging: Boolean) = apply {
            this.enableLogging = enableLogging
        }
        
        @Keep
        fun setPreferredProvider(providerName: String) = apply {
            this.preferredProvider = providerName
        }
        
        @Keep
        fun build(): ThreeDSConfiguration {
            require(directoryServerId.isNotEmpty()) {
                "Directory Server ID is required"
            }
            require(timeout > 0) {
                "Timeout must be positive"
            }
            
            return ThreeDSConfiguration(
                environment = environment,
                directoryServerId = directoryServerId,
                timeout = timeout,
                uiCustomization = uiCustomization,
                enableLogging = enableLogging,
                preferredProvider = preferredProvider
            )
        }
    }
}

/**
 * 3DS environment enumeration.
 */
@Keep
enum class ThreeDSEnvironment {
    @Keep SANDBOX,
    @Keep PRODUCTION
}
