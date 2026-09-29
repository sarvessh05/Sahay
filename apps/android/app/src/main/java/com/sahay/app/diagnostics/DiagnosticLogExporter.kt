package com.sahay.app.diagnostics

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Diagnostic log exporter for Android field nodes.
 * Generates structured JSON diagnostic reports of local mesh radio metrics,
 * sync queue depths, peer encounters, and battery duty cycling for field auditing.
 */
object DiagnosticLogExporter {

    data class MeshTelemetrySnapshot(
        val deviceId: String,
        val appVersion: String = "1.0.0",
        val timestamp: Long = System.currentTimeMillis(),
        val batteryMode: String,
        val totalEnvelopesRelayed: Int,
        val pendingQueueSize: Int,
        val connectedPeersCount: Int,
        val lastSyncTimestamp: Long?,
        val recentErrors: List<String> = emptyList()
    )

    fun exportToJson(snapshot: MeshTelemetrySnapshot): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val formattedDate = dateFormat.format(Date(snapshot.timestamp))
        val lastSyncFormatted = snapshot.lastSyncTimestamp?.let { dateFormat.format(Date(it)) } ?: "NEVER"

        val errorsJson = snapshot.recentErrors.joinToString(separator = ",", prefix = "[", postfix = "]") { "\"$it\"" }

        return """
        {
          "schema_version": "1.0",
          "device_id": "${snapshot.deviceId}",
          "app_version": "${snapshot.appVersion}",
          "export_time": "$formattedDate",
          "battery_operating_mode": "${snapshot.batteryMode}",
          "metrics": {
            "total_envelopes_relayed": ${snapshot.totalEnvelopesRelayed},
            "pending_sync_queue_size": ${snapshot.pendingQueueSize},
            "connected_ble_peers": ${snapshot.connectedPeersCount},
            "last_gateway_sync": "$lastSyncFormatted"
          },
          "recent_diagnostic_errors": $errorsJson
        }
        """.trimIndent()
    }

    fun saveReportToFile(context: Context, snapshot: MeshTelemetrySnapshot): File {
        val fileName = "sahay_diagnostic_${snapshot.deviceId}_${System.currentTimeMillis()}.json"
        val file = File(context.cacheDir, fileName)
        file.writeText(exportToJson(snapshot))
        return file
    }
}
