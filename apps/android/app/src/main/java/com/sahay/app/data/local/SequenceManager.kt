package com.sahay.app.data.local

import com.sahay.app.data.local.dao.SequenceTrackerDao
import com.sahay.app.data.local.entity.SequenceTrackerEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Ensures thread-safe monotonic sequence counter generation per device.
 */
class SequenceManager(
    private val sequenceTrackerDao: SequenceTrackerDao,
    private val deviceId: String
) {
    private val mutex = Mutex()

    suspend fun getNextSequenceNumber(): Long = mutex.withLock {
        val currentSeq = sequenceTrackerDao.getLastSequenceNumber(deviceId) ?: 0L
        val nextSeq = currentSeq + 1
        sequenceTrackerDao.setSequenceNumber(
            SequenceTrackerEntity(deviceId = deviceId, lastSequenceNumber = nextSeq)
        )
        return nextSeq
    }
}
