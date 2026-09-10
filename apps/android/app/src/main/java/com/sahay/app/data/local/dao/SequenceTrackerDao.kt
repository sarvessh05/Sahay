package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.SequenceTrackerEntity

@Dao
interface SequenceTrackerDao {
    @Query("SELECT lastSequenceNumber FROM sequence_tracker WHERE deviceId = :deviceId LIMIT 1")
    suspend fun getLastSequenceNumber(deviceId: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSequenceNumber(tracker: SequenceTrackerEntity)
}
