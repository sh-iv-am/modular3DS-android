package io.hyperswitch.modular_3ds.callbacks

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.models.AuthenticationResponse
import io.hyperswitch.modular_3ds.models.ThreeDSError

/**
 * Callback interface for 3DS authentication operations.
 */
@Keep
interface AuthenticationCallback {
    
    /**
     * Called when authentication is successful.
     * This includes both frictionless and challenge flow completions.
     * 
     * @param response The authentication response containing transaction details
     */
    @Keep
    fun onAuthenticationSuccess(response: AuthenticationResponse)
    
    /**
     * Called when authentication fails.
     * 
     * @param error Details about the authentication failure
     */
    @Keep
    fun onAuthenticationFailure(error: ThreeDSError)
    
    /**
     * Called when a challenge is required and will be presented to the user.
     * The authentication flow will continue with the challenge UI.
     */
    @Keep
    fun onChallengeRequired()
    
    /**
     * Called when the authentication process is cancelled by the user.
     */
    @Keep
    fun onAuthenticationCancelled()
}
