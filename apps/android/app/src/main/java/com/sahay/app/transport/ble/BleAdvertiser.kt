package com.sahay.app.transport.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.os.ParcelUuid
import android.util.Log
import java.util.UUID

object BleAdvertiser {
    private const val TAG = "SahayBleAdvertiser"
    val SAHAY_SERVICE_UUID: ParcelUuid = ParcelUuid(UUID.fromString("0000SAHY-0000-1000-8000-00805F9B34FB"))

    private var advertiser: BluetoothLeAdvertiser? = null
    private var advertiseCallback: AdvertiseCallback? = null
    var isAdvertising = false
        private set

    fun startAdvertising(bluetoothAdapter: BluetoothAdapter?, isGateway: Boolean = false, pendingSosCount: Int = 0) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Log.w(TAG, "Bluetooth not enabled for advertising")
            return
        }

        advertiser = bluetoothAdapter.bluetoothLeAdvertiser
        if (advertiser == null) return

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_BALANCED)
            .setConnectable(true)
            .setTimeout(0)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .build()

        val flagsData = byteArrayOf(
            if (isGateway) 1.toByte() else 0.toByte(),
            pendingSosCount.toByte()
        )

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .addServiceUuid(SAHAY_SERVICE_UUID)
            .addServiceData(SAHAY_SERVICE_UUID, flagsData)
            .build()

        advertiseCallback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                super.onStartSuccess(settingsInEffect)
                isAdvertising = true
                Log.i(TAG, "Sahay BLE Advertising started successfully")
            }

            override fun onStartFailure(errorCode: Int) {
                super.onStartFailure(errorCode)
                isAdvertising = false
                Log.e(TAG, "Sahay BLE Advertising failed with code: $errorCode")
            }
        }

        try {
            advertiser?.startAdvertising(settings, data, advertiseCallback)
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing Bluetooth permissions for advertising: ${e.message}")
        }
    }

    fun stopAdvertising() {
        if (advertiser != null && advertiseCallback != null) {
            try {
                advertiser?.stopAdvertising(advertiseCallback)
            } catch (e: SecurityException) {
                Log.e(TAG, "Security exception stopping advertiser: ${e.message}")
            }
            isAdvertising = false
        }
    }
}
