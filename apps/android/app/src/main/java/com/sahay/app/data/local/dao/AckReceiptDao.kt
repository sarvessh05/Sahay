package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.AckReceiptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AckReceiptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAck(ack: AckReceiptEntity)

    @Query("SELECT * FROM ack_receipts WHERE incidentId = :incidentId ORDER BY receivedAt DESC")
    fun observeAcksForIncident(incidentId: String): Flow<List<AckReceiptEntity>>

    @Query("SELECT * FROM ack_receipts WHERE incidentId = :incidentId AND ackType = :ackType LIMIT 1")
    suspend fun getAck(incidentId: String, ackType: String): AckReceiptEntity?
}
