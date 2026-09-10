package com.sahay.app.security

import java.util.UUID

/**
 * Core DTN Message Envelope representation for mesh transport and gateway sync.
 */
data class MessageEnvelope(
    val envelopeId: String,
    val senderId: String,
    val senderPublicKey: String,
    val sequenceNumber: Long,
    val timestamp: Long,
    val ttlSeconds: Int,
    val hopCount: Int,
    val payloadType: String,
    val payloadJson: String,
    val signature: String
)

/**
 * Helper to construct and cryptographically sign outgoing DTN Message Envelopes.
 */
object EnvelopeSigner {

    const val PAYLOAD_INCIDENT_CREATED = "INCIDENT_CREATED"
    const val PAYLOAD_TRIAGE_UPDATED = "TRIAGE_UPDATED"
    const val PAYLOAD_CLAIM_INTENT = "CLAIM_INTENT"
    const val PAYLOAD_DELIVERY_ACK = "DELIVERY_ACK"

    fun createAndSignEnvelope(
        senderId: String,
        sequenceNumber: Long,
        payloadType: String,
        payloadJson: String,
        ttlSeconds: Int = 86400,
        hopCount: Int = 0
    ): MessageEnvelope {
        val envelopeId = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        val pubKeyBase64 = KeystoreManager.getPublicKeyBase64()

        // Canonical string representation for cryptographic signing
        val canonicalPayload = "$envelopeId:$senderId:$sequenceNumber:$timestamp:$payloadType:$payloadJson"
        val signature = KeystoreManager.signData(canonicalPayload.toByteArray(Charsets.UTF_8))

        return MessageEnvelope(
            envelopeId = envelopeId,
            senderId = senderId,
            senderPublicKey = pubKeyBase64,
            sequenceNumber = sequenceNumber,
            timestamp = timestamp,
            ttlSeconds = ttlSeconds,
            hopCount = hopCount,
            payloadType = payloadType,
            payloadJson = payloadJson,
            signature = signature
        )
    }

    fun verifyEnvelope(envelope: MessageEnvelope): Boolean {
        val canonicalPayload = "${envelope.envelopeId}:${envelope.senderId}:${envelope.sequenceNumber}:${envelope.timestamp}:${envelope.payloadType}:${envelope.payloadJson}"
        return KeystoreManager.verifySignature(
            dataBytes = canonicalPayload.toByteArray(Charsets.UTF_8),
            signatureBase64 = envelope.signature,
            publicKeyBase64 = envelope.senderPublicKey
        )
    }
}
