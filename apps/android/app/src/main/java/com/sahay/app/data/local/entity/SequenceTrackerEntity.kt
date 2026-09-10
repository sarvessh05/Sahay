package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sequence_tracker")
data class SequenceTrackerEntity(
    @PrimaryKey
    val deviceId: String,
    val lastSequenceNumber: Long
)
