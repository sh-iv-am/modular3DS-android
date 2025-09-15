package io.hyperswitch.modular_3ds.callbacks

import androidx.annotation.Keep
import io.hyperswitch.modular_3ds.models.AuthenticationParameters
import io.hyperswitch.modular_3ds.models.ThreeDSError

/**
 * Callback interface for getting authentication request parameters.
 */
@Keep
interface AuthParametersCallback {
    
    /**
     * Called when authentication parameters are successfully retrieved.
     */
    @Keep
    fun onAuthParametersSuccess(parameters: AuthenticationParameters)
    
    /**
     * Called when getting authentication parameters fails.
     */
    @Keep
    fun onAuthParametersFailure(error: ThreeDSError)
}
