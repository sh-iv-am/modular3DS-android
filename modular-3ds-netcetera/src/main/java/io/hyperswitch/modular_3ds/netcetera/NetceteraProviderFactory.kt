package io.hyperswitch.modular_3ds.netcetera

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.models.ThreeDSConfiguration
import io.hyperswitch.modular_3ds.provider.ProviderFactory
import io.hyperswitch.modular_3ds.provider.ThreeDSProvider

/**
 * Factory for creating Netcetera ThreeDSProvider instances
 * This class is automatically discovered by the ProviderRegistry through reflection
 */
@Keep
class NetceteraProviderFactory : ProviderFactory {
    
    override fun createProvider(): ThreeDSProvider {
        return NetceteraThreeDSProvider()
    }
    
    override fun getProviderName(): String = "Netcetera"
    
    override fun getProviderVersion(): String = "2.5.2.0"
    
    override fun isAvailable(): Boolean {
        return try {
            // Check if Netcetera SDK classes are available on the classpath
            // This ensures the provider is only used when the Netcetera SDK is actually included
            Class.forName("com.netcetera.threeds.sdk.api.ThreeDS2Service")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }
    
    override fun getPriority(): Int = 50 // Medium priority
    
    override fun supportsConfiguration(configuration: ThreeDSConfiguration): Boolean {
        // TODO: Implement based on Netcetera SDK capabilities
        // Check if the configuration is compatible with Netcetera SDK
        return true // Placeholder
    }
    
    override fun getSupportedFeatures(): List<String> {
        return listOf(
            "3DS2.2",
            "3DS2.1", 
            "frictionless_flow",
            "challenge_flow",
            "app_based_authentication",
            "browser_based_authentication"
        )
    }
}
