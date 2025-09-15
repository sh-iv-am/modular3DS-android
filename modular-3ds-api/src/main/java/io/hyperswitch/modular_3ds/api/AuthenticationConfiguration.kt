package io.hyperswitch.modular_3ds.api

import io.hyperswitch.modular_3ds.models.ThreeDSEnvironment
import io.hyperswitch.modular_3ds.models.UiCustomization

/**
 * Configuration for 3DS authentication session
 */
data class AuthenticationConfiguration(
    val apiKey: String,
    val environment: ThreeDSEnvironment,
    val uiCustomization: UiCustomization? = null
)
