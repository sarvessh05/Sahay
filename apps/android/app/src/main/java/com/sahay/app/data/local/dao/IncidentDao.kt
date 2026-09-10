package com.sahay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahay.app.data.local.entity.IncidentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateIncident(incident: IncidentEntity)

    @Query("SELECT * FROM incidents ORDER BY createdAt DESC")
    fun observeAllIncidents(): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id LIMIT 1")
    fun observeIncidentById(id: String): Flow<IncidentEntity?>

    @Query("SELECT * FROM incidents WHERE id = :id LIMIT 1")
    suspend fun getIncidentById(id: String): IncidentEntity?

    @Query("UPDATE incidents SET status = :status, assignedUnit = :assignedUnit, etaMinutes = :etaMinutes, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateIncidentStatus(
        id: String,
        status: String,
        assignedUnit: String?,
        etaMinutes: Int?,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("UPDATE incidents SET victimCount = :victimCount, medicalConditionsJson = :conditionsJson, landmark = :landmark, status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTriageInfo(
        id: String,
        victimCount: String,
        conditionsJson: String,
        landmark: String,
        status: String,
        updatedAt: Long = System.currentTimeMillis()
    )
}
