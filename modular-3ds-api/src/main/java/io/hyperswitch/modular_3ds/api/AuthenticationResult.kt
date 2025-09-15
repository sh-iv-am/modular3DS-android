package io.hyperswitch.modular_3ds.api

/**
 * Result of authentication operations
 */
sealed class AuthenticationResult {
    object Success : AuthenticationResult()
    data class Error(val message: String) : AuthenticationResult()
    object Challenge : AuthenticationResult()
}
