package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_envelopes")
data class MessageEnvelopeEntity(
    @PrimaryKey
    val envelopeId: String,
    val senderId: String,
    val senderPublicKey: String,
    val sequenceNumber: Long,
    val timestamp: Long,
    val ttlSeconds: Int,
    val hopCount: Int,
    val payloadType: String,
    val payloadJson: String,
    val signature: String,
    val status: String = "PENDING"
)
