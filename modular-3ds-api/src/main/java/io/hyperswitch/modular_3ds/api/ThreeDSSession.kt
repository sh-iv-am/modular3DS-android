package io.hyperswitch.modular_3ds.api

import io.hyperswitch.modular_3ds.ThreeDSManager
import io.hyperswitch.modular_3ds.callbacks.TransactionCallback
import io.hyperswitch.modular_3ds.models.ThreeDSError
import io.hyperswitch.modular_3ds.models.TransactionRequest

/**
 * Unified session for 3DS authentication
 */
class ThreeDSSession internal constructor(
    private val threeDSManager: ThreeDSManager
) {
    
    /**
     * Create a transaction for 3DS authentication
     */
    fun createTransaction(
        directoryServerId: String?,
        messageVersion: String,
        cardNetwork: String
    ): ThreeDSTransaction? {
        var transaction: ThreeDSTransaction? = null
        
        val transactionRequest = TransactionRequest(
            messageVersion = messageVersion,
            directoryServerId = directoryServerId,
            cardNetwork = cardNetwork
        )
        
        // Use a blocking approach for simplicity in the unified API
        val semaphore = java.util.concurrent.Semaphore(0)
        
        threeDSManager.createTransaction(transactionRequest, object : TransactionCallback {
            override fun onTransactionSuccess(response: io.hyperswitch.modular_3ds.models.TransactionResponse) {
                transaction = ThreeDSTransaction(response.transactionId, threeDSManager)
                semaphore.release()
            }
            
            override fun onTransactionFailure(error: ThreeDSError) {
                transaction = null
                semaphore.release()
            }
        })
        
        // Wait for the transaction creation to complete
        try {
            semaphore.acquire()
        } catch (e: InterruptedException) {
            return null
        }
        
        return transaction
    }
}
