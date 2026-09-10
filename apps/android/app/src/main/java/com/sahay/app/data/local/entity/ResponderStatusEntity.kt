package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "responder_status")
data class ResponderStatusEntity(
    @PrimaryKey
    val responderId: String,
    val unitName: String,
    val role: String,
    val activeClaimIncidentId: String? = null,
    val status: String = "AVAILABLE",
    val updatedAt: Long = System.currentTimeMillis()
)
