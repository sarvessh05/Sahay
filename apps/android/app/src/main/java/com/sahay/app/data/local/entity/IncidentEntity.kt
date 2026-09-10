package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val landmark: String,
    val victimCount: String,
    val medicalConditionsJson: String,
    val status: String,
    val severity: String,
    val assignedUnit: String? = null,
    val etaMinutes: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
