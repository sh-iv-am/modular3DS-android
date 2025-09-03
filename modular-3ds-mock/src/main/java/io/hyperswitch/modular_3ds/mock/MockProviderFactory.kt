package io.hyperswitch.modular_3ds.mock

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.models.ThreeDSConfiguration
import io.hyperswitch.modular_3ds.provider.ProviderFactory
import io.hyperswitch.modular_3ds.provider.ThreeDSProvider

/**
 * Factory for creating mock 3DS provider instances.
 * Used for testing and development without requiring actual 3DS SDK dependencies.
 */
@Keep
class MockProviderFactory : ProviderFactory {
    
    override fun createProvider(): ThreeDSProvider {
        return MockThreeDSProvider()
    }
    
    override fun getProviderName(): String = "mock"
    
    override fun getProviderVersion(): String = "1.0.0"
    
    override fun isAvailable(): Boolean = true // Mock provider is always available
    
    override fun getPriority(): Int = 10 // Low priority, only used when no real providers available
    
    override fun supportsConfiguration(configuration: ThreeDSConfiguration): Boolean {
        // Mock provider supports all configurations
        return true
    }
    
    override fun getSupportedFeatures(): List<String> {
        return listOf(
            "frictionless_authentication",
            "challenge_flow",
            "ui_customization",
            "emvco_2.2.0",
            "testing_scenarios"
        )
    }
}
