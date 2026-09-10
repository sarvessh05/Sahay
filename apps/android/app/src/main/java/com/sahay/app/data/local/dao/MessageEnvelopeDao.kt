package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageEnvelopeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnvelope(envelope: MessageEnvelopeEntity)

    @Query("SELECT * FROM message_envelopes WHERE status = 'PENDING' ORDER BY timestamp ASC")
    fun observePendingEnvelopes(): Flow<List<MessageEnvelopeEntity>>

    @Query("SELECT * FROM message_envelopes WHERE envelopeId = :envelopeId LIMIT 1")
    suspend fun getEnvelopeById(envelopeId: String): MessageEnvelopeEntity?

    @Query("UPDATE message_envelopes SET status = :status WHERE envelopeId = :envelopeId")
    suspend fun updateStatus(envelopeId: String, status: String)

    @Query("DELETE FROM message_envelopes WHERE (timestamp + (ttlSeconds * 1000)) < :currentTimeMs")
    suspend fun purgeExpiredEnvelopes(currentTimeMs: Long = System.currentTimeMillis())
}
