package com.sahay.app.transport.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log

object GattClientManager {
    private const val TAG = "SahayGattClient"

    fun connectToPeer(
        context: Context,
        bluetoothAdapter: BluetoothAdapter?,
        deviceAddress: String,
        onConnected: () -> Unit = {},
        onDisconnected: () -> Unit = {}
    ) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return

        val device = try {
            bluetoothAdapter.getRemoteDevice(deviceAddress)
        } catch (e: Exception) {
            Log.e(TAG, "Invalid remote device address $deviceAddress: ${e.message}")
            return
        }

        val callback = object : BluetoothGattCallback() {
            override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
                super.onConnectionStateChange(gatt, status, newState)
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    Log.i(TAG, "Connected to mesh peer $deviceAddress")
                    try {
                        gatt?.discoverServices()
                    } catch (e: SecurityException) {
                        Log.e(TAG, "Security exception discovering services: ${e.message}")
                    }
                    onConnected()
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    Log.i(TAG, "Disconnected from mesh peer $deviceAddress")
                    onDisconnected()
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
                super.onServicesDiscovered(gatt, status)
                Log.i(TAG, "Discovered GATT services on peer $deviceAddress")
            }
        }

        try {
            device.connectGatt(context, false, callback)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception connecting GATT: ${e.message}")
        }
    }
}
