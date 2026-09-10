package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ack_receipts")
data class AckReceiptEntity(
    @PrimaryKey
    val ackId: String,
    val incidentId: String,
    val originDeviceId: String,
    val ackType: String,
    val responderUnit: String? = null,
    val etaMinutes: Int? = null,
    val receivedAt: Long = System.currentTimeMillis()
)
