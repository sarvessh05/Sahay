package com.sahay.app.transport.dtn

import com.sahay.app.data.local.entity.MessageEnvelopeEntity

object PriorityQueueManager {

    fun getPayloadPriority(payloadType: String): Int {
        return when (payloadType) {
            "INCIDENT_CREATED" -> 0
            "TRIAGE_UPDATED" -> 1
            "CLAIM_INTENT" -> 2
            "DELIVERY_ACK" -> 3
            else -> 4
        }
    }

    fun sortEnvelopesByPriority(envelopes: List<MessageEnvelopeEntity>): List<MessageEnvelopeEntity> {
        return envelopes.sortedWith(
            compareBy(
                { getPayloadPriority(it.payloadType) },
                { it.timestamp }
            )
        )
    }
}
