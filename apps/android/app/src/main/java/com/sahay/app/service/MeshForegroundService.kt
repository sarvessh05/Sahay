package com.sahay.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sahay.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BatteryDutyMode(val label: String, val scanDurationMs: Long, val restDurationMs: Long) {
    NORMAL("Normal Mode", 10000L, 10000L),
    LOW_BATTERY("Low Battery Saver", 5000L, 30000L),
    CRITICAL_BATTERY("Critical Duty Mode", 3000L, 60000L),
    EXTREME_SAVER("Emergency Only", 0L, 0L)
}

class MeshForegroundService : Service() {

    private val binder = MeshServiceBinder()
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var dutyCycleJob: Job? = null

    private val _currentDutyMode = MutableStateFlow(BatteryDutyMode.NORMAL)
    val currentDutyMode: StateFlow<BatteryDutyMode> = _currentDutyMode.asStateFlow()

    private val _isMeshActive = MutableStateFlow(false)
    val isMeshActive: StateFlow<Boolean> = _isMeshActive.asStateFlow()

    inner class MeshServiceBinder : Binder() {
        fun getService(): MeshForegroundService = this@MeshForegroundService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification("Sahay Mesh Engine Active", "Background DTN Mesh Radio Active")
        startForeground(NOTIFICATION_ID, notification)
        startMeshEngine()
        return START_STICKY
    }

    fun setDutyMode(mode: BatteryDutyMode) {
        _currentDutyMode.value = mode
        startDutyCycleLoop()
    }

    fun startMeshEngine() {
        _isMeshActive.value = true
        startDutyCycleLoop()
    }

    fun stopMeshEngine() {
        _isMeshActive.value = false
        dutyCycleJob?.cancel()
    }

    private fun startDutyCycleLoop() {
        dutyCycleJob?.cancel()
        dutyCycleJob = serviceScope.launch {
            while (_isMeshActive.value) {
                val mode = _currentDutyMode.value
                if (mode == BatteryDutyMode.EXTREME_SAVER) {
                    delay(5000)
                    continue
                }
                // Simulated BLE Scan Phase
                delay(mode.scanDurationMs)
                // Rest Phase
                delay(mode.restDurationMs)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sahay Emergency Mesh Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(title: String, content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "sahay_mesh_service_channel"
        private const val NOTIFICATION_ID = 8942
    }
}
