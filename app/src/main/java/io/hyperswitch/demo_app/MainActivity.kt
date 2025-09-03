package io.hyperswitch.demo_app

import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import io.hyperswitch.modular_3ds.ThreeDSManager
import io.hyperswitch.modular_3ds.callbacks.AuthenticationCallback
import io.hyperswitch.modular_3ds.callbacks.InitializationCallback
import io.hyperswitch.modular_3ds.models.*
import io.hyperswitch.modular_3ds.netcetera.NetceteraProviderFactory
import io.hyperswitch.modular_3ds.provider.ProviderRegistry

class MainActivity : AppCompatActivity() {
    
    private lateinit var statusText: TextView
    private lateinit var initButton: Button
    private lateinit var authButton: Button
    private lateinit var providersButton: Button
    
    private val threeDSManager = ThreeDSManager.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Register mock provider for testing
        ProviderRegistry.registerProvider(NetceteraProviderFactory())
        
        setupUI()
    }
    
    private fun setupUI() {
        val layout = LinearLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        
        val titleText = TextView(this).apply {
            text = "Modular 3DS Demo"
            textSize = 24f
            gravity = Gravity.CENTER
        }
        
        statusText = TextView(this).apply {
            text = "Ready to test 3DS authentication"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 32)
        }
        
        providersButton = Button(this).apply {
            text = "Check Available Providers"
            setOnClickListener { checkProviders() }
        }
        
        initButton = Button(this).apply {
            text = "Initialize 3DS"
            setOnClickListener { initialize3DS() }
        }
        
        authButton = Button(this).apply {
            text = "Test Authentication"
            isEnabled = false
            setOnClickListener { testAuthentication() }
        }
        
        layout.addView(titleText)
        layout.addView(statusText)
        layout.addView(providersButton)
        layout.addView(initButton)
        layout.addView(authButton)
        
        setContentView(layout)
    }
    
    private fun checkProviders() {
        val providers = ThreeDSManager.getAvailableProviders()
        val providerInfo = ThreeDSManager.getProviderInfo()
        
        val message = if (providers.isEmpty()) {
            "No providers available"
        } else {
            "Available providers:\n" + providerInfo.joinToString("\n") { 
                "${it.name} v${it.version} (priority: ${it.priority})"
            }
        }
        
        statusText.text = message
        Log.d("3DS_DEMO", message)
    }
    
    private fun initialize3DS() {
        statusText.text = "Initializing 3DS..."
        
        val configuration = ThreeDSConfiguration.Builder()
            .setEnvironment(ThreeDSEnvironment.SANDBOX)
            .setDirectoryServerId("test-ds-id")
            .setTimeout(30000)
            .setEnableLogging(true)
            .build()
        
        threeDSManager.initialize(this, configuration, object : InitializationCallback {
            override fun onInitializationSuccess() {
                runOnUiThread {
                    statusText.text = "3DS initialized successfully with provider: ${threeDSManager.getCurrentProvider()}"
                    authButton.isEnabled = true
                    Toast.makeText(this@MainActivity, "3DS Ready!", Toast.LENGTH_SHORT).show()
                }
                Log.d("3DS_DEMO", "Initialization successful")
            }
            
            override fun onInitializationFailure(error: ThreeDSError) {
                runOnUiThread {
                    statusText.text = "Initialization failed: ${error.message}"
                    authButton.isEnabled = false
                    Toast.makeText(this@MainActivity, "Init failed: ${error.message}", Toast.LENGTH_LONG).show()
                }
                Log.e("3DS_DEMO", "Initialization failed: ${error.message}", )
            }
        })
    }
    
    private fun testAuthentication() {
        statusText.text = "Testing authentication..."
        
        val request = AuthenticationRequest(
            transactionId = "test-txn-${System.currentTimeMillis()}",
            amount = "100.00",
            currency = "USD",
            cardNumber = "4000000000000000", // Test card for frictionless flow
            expiryMonth = "12",
            expiryYear = "25",
            merchantName = "Test Merchant",
            merchantCategoryCode = "5411",
            acquirerBin = "123456",
            acquirerMerchantId = "test-merchant-123",
            deviceData = null,
            billingAddress = null,
            shippingAddress = null,
            email = "test@example.com",
            phoneNumber = "+1234567890"
        )
        
        threeDSManager.authenticate(request, object : AuthenticationCallback {
            override fun onAuthenticationSuccess(response: AuthenticationResponse) {
                runOnUiThread {
                    val message = "Authentication successful!\n" +
                            "Status: ${response.status}\n" +
                            "ECI: ${response.eci}\n" +
                            "Liability Shift: ${response.liabilityShift}\n" +
                            "Challenge Required: ${response.challengeRequired}"
                    statusText.text = message
                    Toast.makeText(this@MainActivity, "Auth Success!", Toast.LENGTH_SHORT).show()
                }
                Log.d("3DS_DEMO", "Authentication successful: ${response.status}")
            }
            
            override fun onAuthenticationFailure(error: ThreeDSError) {
                runOnUiThread {
                    statusText.text = "Authentication failed: ${error.message}"
                    Toast.makeText(this@MainActivity, "Auth failed: ${error.message}", Toast.LENGTH_LONG).show()
                }
                Log.e("3DS_DEMO", "Authentication failed: ${error.message}")
            }
            
            override fun onChallengeRequired() {
                runOnUiThread {
                    statusText.text = "Challenge required - presenting challenge UI..."
                    Toast.makeText(this@MainActivity, "Challenge required", Toast.LENGTH_SHORT).show()
                }
                Log.d("3DS_DEMO", "Challenge required")
            }
            
            override fun onAuthenticationCancelled() {
                runOnUiThread {
                    statusText.text = "Authentication cancelled by user"
                    Toast.makeText(this@MainActivity, "Authentication cancelled", Toast.LENGTH_SHORT).show()
                }
                Log.d("3DS_DEMO", "Authentication cancelled")
            }
        })
    }
    
    override fun onDestroy() {
        super.onDestroy()
        threeDSManager.cleanup()
    }
}
