package com.sahay.app.transport.dtn

import com.sahay.app.data.local.entity.MessageEnvelopeEntity

enum class HandshakeStep {
    IDLE,
    HELLO,
    INVENTORY_SUMMARY,
    REQUEST_ENVELOPES,
    DATA_TRANSFER,
    COMPLETED
}

data class PeerHandshakeState(
    val peerDeviceId: String,
    val currentStep: HandshakeStep = HandshakeStep.IDLE,
    val pendingEnvelopesToRequest: List<String> = emptyList(),
    val isTransferActive: Boolean = false
)

object HandshakeManager {

    fun buildInventorySummary(localEnvelopes: List<MessageEnvelopeEntity>): List<String> {
        return localEnvelopes.map { it.envelopeId }
    }

    fun computeMissingEnvelopes(localIds: List<String>, remoteIds: List<String>): List<String> {
        return remoteIds.filter { !localIds.contains(it) }
    }
}
