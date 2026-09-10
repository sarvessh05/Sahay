package com.sahay.app.transport.ble

import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.content.Context
import android.util.Log
import java.util.UUID

object GattServerManager {
    private const val TAG = "SahayGattServer"

    val CHARACTERISTIC_HANDSHAKE_UUID: UUID = UUID.fromString("0000SAH1-0000-1000-8000-00805F9B34FB")
    val CHARACTERISTIC_DATA_UUID: UUID = UUID.fromString("0000SAH2-0000-1000-8000-00805F9B34FB")

    private var gattServer: BluetoothGattServer? = null

    fun startServer(context: Context) {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            ?: return

        val callback = object : BluetoothGattServerCallback() {
            override fun onCharacteristicReadRequest(
                device: android.bluetooth.BluetoothDevice?,
                requestId: Int,
                offset: Int,
                characteristic: BluetoothGattCharacteristic?
            ) {
                super.onCharacteristicReadRequest(device, requestId, offset, characteristic)
                try {
                    val sampleResponse = "HELLO_FROM_SAHAY_NODE".toByteArray(Charsets.UTF_8)
                    if (device != null) {
                        gattServer?.sendResponse(device, requestId, 0, offset, sampleResponse)
                    }
                } catch (e: SecurityException) {
                    Log.e(TAG, "Gatt response security exception: ${e.message}")
                }
            }
        }

        try {
            gattServer = bluetoothManager.openGattServer(context, callback)
            val service = BluetoothGattService(
                BleAdvertiser.SAHAY_SERVICE_UUID.uuid,
                BluetoothGattService.SERVICE_TYPE_PRIMARY
            )

            val handshakeChar = BluetoothGattCharacteristic(
                CHARACTERISTIC_HANDSHAKE_UUID,
                BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_WRITE,
                BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE
            )

            val dataChar = BluetoothGattCharacteristic(
                CHARACTERISTIC_DATA_UUID,
                BluetoothGattCharacteristic.PROPERTY_WRITE,
                BluetoothGattCharacteristic.PERMISSION_WRITE
            )

            service.addCharacteristic(handshakeChar)
            service.addCharacteristic(dataChar)
            gattServer?.addService(service)
            Log.i(TAG, "GATT Server started with Sahay emergency service UUID")
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception starting GATT server: ${e.message}")
        }
    }

    fun stopServer() {
        try {
            gattServer?.close()
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception closing GATT server: ${e.message}")
        }
        gattServer = null
    }
}
