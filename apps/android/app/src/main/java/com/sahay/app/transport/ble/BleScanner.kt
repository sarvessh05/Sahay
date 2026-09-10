package com.sahay.app.transport.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiscoveredPeerNode(
    val deviceAddress: String,
    val deviceName: String,
    val rssi: Int,
    val isGateway: Boolean,
    val pendingSosCount: Int,
    val lastSeenAt: Long = System.currentTimeMillis()
)

object BleScanner {
    private const val TAG = "SahayBleScanner"

    private var scanner: BluetoothLeScanner? = null
    private var scanCallback: ScanCallback? = null
    var isScanning = false
        private set

    private val _discoveredPeers = MutableStateFlow<List<DiscoveredPeerNode>>(emptyList())
    val discoveredPeers: StateFlow<List<DiscoveredPeerNode>> = _discoveredPeers.asStateFlow()

    fun startScanning(bluetoothAdapter: BluetoothAdapter?) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Log.w(TAG, "Bluetooth disabled for scanning")
            return
        }

        scanner = bluetoothAdapter.bluetoothLeScanner
        if (scanner == null) return

        val filter = ScanFilter.Builder()
            .setServiceUuid(BleAdvertiser.SAHAY_SERVICE_UUID)
            .build()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_BALANCED)
            .build()

        scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                super.onScanResult(callbackType, result)
                if (result?.device == null) return

                val address = result.device.address ?: "00:11:22:33:44:55"
                val name = try { result.device.name ?: "Peer Node ${address.takeLast(5)}" } catch (e: SecurityException) { "Peer Node ${address.takeLast(5)}" }
                val rssi = result.rssi

                val serviceData = result.scanRecord?.getServiceData(BleAdvertiser.SAHAY_SERVICE_UUID)
                val isGateway = if (serviceData != null && serviceData.isNotEmpty()) serviceData[0] == 1.toByte() else false
                val pendingSos = if (serviceData != null && serviceData.size > 1) serviceData[1].toInt() else 0

                val node = DiscoveredPeerNode(
                    deviceAddress = address,
                    deviceName = name,
                    rssi = rssi,
                    isGateway = isGateway,
                    pendingSosCount = pendingSos
                )

                val updatedList = _discoveredPeers.value.filter { it.deviceAddress != address } + node
                _discoveredPeers.value = updatedList
            }

            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                isScanning = false
                Log.e(TAG, "BLE Scan failed with code: $errorCode")
            }
        }

        try {
            scanner?.startScan(listOf(filter), settings, scanCallback)
            isScanning = true
            Log.i(TAG, "Sahay BLE Scanning started")
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing Bluetooth permissions for scan: ${e.message}")
        }
    }

    fun stopScanning() {
        if (scanner != null && scanCallback != null) {
            try {
                scanner?.stopScan(scanCallback)
            } catch (e: SecurityException) {
                Log.e(TAG, "Security exception stopping scanner: ${e.message}")
            }
            isScanning = false
        }
    }
}
