package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.SyncQueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncQueueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSyncItem(item: SyncQueueEntity)

    @Query("SELECT * FROM sync_queue WHERE syncStatus = 'QUEUED' ORDER BY priority ASC, id ASC")
    fun observeQueue(): Flow<List<SyncQueueEntity>>

    @Query("UPDATE sync_queue SET syncStatus = :status, lastAttemptAt = :timestamp WHERE envelopeId = :envelopeId")
    suspend fun updateSyncStatus(
        envelopeId: String,
        status: String,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM sync_queue WHERE syncStatus = 'COMPLETED'")
    suspend fun clearCompleted()
}
