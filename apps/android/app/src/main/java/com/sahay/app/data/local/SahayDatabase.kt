package com.sahay.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sahay.app.data.local.dao.AckReceiptDao
import com.sahay.app.data.local.dao.IncidentDao
import com.sahay.app.data.local.dao.MessageEnvelopeDao
import com.sahay.app.data.local.dao.ResponderStatusDao
import com.sahay.app.data.local.dao.SequenceTrackerDao
import com.sahay.app.data.local.dao.SyncQueueDao
import com.sahay.app.data.local.entity.AckReceiptEntity
import com.sahay.app.data.local.entity.IncidentEntity
import com.sahay.app.data.local.entity.MessageEnvelopeEntity
import com.sahay.app.data.local.entity.ResponderStatusEntity
import com.sahay.app.data.local.entity.SequenceTrackerEntity
import com.sahay.app.data.local.entity.SyncQueueEntity

@Database(
    entities = [
        IncidentEntity::class,
        MessageEnvelopeEntity::class,
        SyncQueueEntity::class,
        ResponderStatusEntity::class,
        AckReceiptEntity::class,
        SequenceTrackerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SahayDatabase : RoomDatabase() {

    abstract fun incidentDao(): IncidentDao
    abstract fun messageEnvelopeDao(): MessageEnvelopeDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun responderStatusDao(): ResponderStatusDao
    abstract fun ackReceiptDao(): AckReceiptDao
    abstract fun sequenceTrackerDao(): SequenceTrackerDao

    companion object {
        @Volatile
        private var INSTANCE: SahayDatabase? = null

        fun getInstance(context: Context): SahayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SahayDatabase::class.java,
                    "sahay_offline_db"
                )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
