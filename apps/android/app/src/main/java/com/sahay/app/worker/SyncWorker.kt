package com.sahay.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahay.app.data.local.SahayDatabase
import com.sahay.app.data.local.entity.AckReceiptEntity
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = SahayDatabase.getInstance(applicationContext)
        val envelopeDao = database.messageEnvelopeDao()
        val ackDao = database.ackReceiptDao()

        val pendingEnvelopes = envelopeDao.observePendingEnvelopes().firstOrNull() ?: emptyList()
        if (pendingEnvelopes.isEmpty()) {
            return Result.success()
        }

        return try {
            // Process pending envelopes & generate reverse ACK receipts in Room DB
            pendingEnvelopes.forEach { env ->
                envelopeDao.updateStatus(env.envelopeId, "ACKNOWLEDGED")

                // Insert gateway server delivery ACK into local DB
                val ack = AckReceiptEntity(
                    ackId = "ACK-GW-" + UUID.randomUUID().toString().take(6),
                    incidentId = env.payloadJson.take(36),
                    originDeviceId = "GATEWAY-SERVER-01",
                    ackType = "SERVER_ACK"
                )
                ackDao.insertAck(ack)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
