package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.ResponderStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResponderStatusDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateResponder(status: ResponderStatusEntity)

    @Query("SELECT * FROM responder_status WHERE responderId = :responderId LIMIT 1")
    fun observeResponderStatus(responderId: String): Flow<ResponderStatusEntity?>

    @Query("SELECT * FROM responder_status WHERE responderId = :responderId LIMIT 1")
    suspend fun getResponderStatus(responderId: String): ResponderStatusEntity?
}
