package io.hyperswitch.modular_3ds.provider

import androidx.annotation.Keep

/**
 * Registry for managing available 3DS providers.
 * This will be enhanced with compile-time provider detection in later phases.
 */
@Keep
object ProviderRegistry {
    
    private val registeredFactories = mutableListOf<ProviderFactory>()
    
    /**
     * Register a provider factory manually.
     * This is used for testing and custom provider registration.
     */
    @Keep
    fun registerProvider(factory: ProviderFactory) {
        synchronized(registeredFactories) {
            // Remove existing factory with same name
            registeredFactories.removeAll { it.getProviderName() == factory.getProviderName() }
            registeredFactories.add(factory)
        }
    }
    
    /**
     * Unregister a provider factory.
     */
    @Keep
    fun unregisterProvider(providerName: String) {
        synchronized(registeredFactories) {
            registeredFactories.removeAll { it.getProviderName() == providerName }
        }
    }
    
    /**
     * Get all available provider factories.
     * In future versions, this will include compile-time detected providers.
     */
    @Keep
    fun getAvailableProviders(): List<ProviderFactory> {
        synchronized(registeredFactories) {
            return registeredFactories.toList()
        }
    }
    
    /**
     * Get a specific provider factory by name.
     */
    @Keep
    fun getProvider(name: String): ProviderFactory? {
        synchronized(registeredFactories) {
            return registeredFactories.find { it.getProviderName() == name }
        }
    }
    
    /**
     * Clear all registered providers.
     * Useful for testing.
     */
    @Keep
    fun clearProviders() {
        synchronized(registeredFactories) {
            registeredFactories.clear()
        }
    }
    
    /**
     * Get providers sorted by priority (highest first).
     */
    @Keep
    fun getProvidersByPriority(): List<ProviderFactory> {
        synchronized(registeredFactories) {
            return registeredFactories.sortedByDescending { it.getPriority() }
        }
    }
}
