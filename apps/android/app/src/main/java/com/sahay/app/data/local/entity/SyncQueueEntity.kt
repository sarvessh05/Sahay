package com.sahay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val envelopeId: String,
    val priority: Int,
    val syncStatus: String = "QUEUED",
    val retryCount: Int = 0,
    val lastAttemptAt: Long = 0
)
