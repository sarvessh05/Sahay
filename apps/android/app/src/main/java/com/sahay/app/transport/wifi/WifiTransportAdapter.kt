package com.sahay.app.transport.wifi

import android.content.Context
import android.net.wifi.p2p.WifiP2pManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WifiPeerNode(
    val deviceName: String,
    val deviceAddress: String,
    val status: String
)

object WifiTransportAdapter {
    private const val TAG = "SahayWifiAdapter"

    private val _discoveredWifiPeers = MutableStateFlow<List<WifiPeerNode>>(emptyList())
    val discoveredWifiPeers: StateFlow<List<WifiPeerNode>> = _discoveredWifiPeers.asStateFlow()

    private var wifiP2pManager: WifiP2pManager? = null
    private var channel: WifiP2pManager.Channel? = null

    fun initializeWifiTransport(context: Context) {
        wifiP2pManager = context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
        if (wifiP2pManager != null) {
            channel = wifiP2pManager?.initialize(context, context.mainLooper, null)
            Log.i(TAG, "Wi-Fi Direct / Local LAN Secondary Transport Adapter Initialized")
        }
    }

    fun discoverWifiPeers() {
        if (wifiP2pManager == null || channel == null) return

        try {
            wifiP2pManager?.discoverPeers(channel, object : WifiP2pManager.ActionListener {
                override fun onSuccess() {
                    Log.i(TAG, "Wi-Fi Direct peer discovery initiated")
                }

                override fun onFailure(reasonCode: Int) {
                    Log.w(TAG, "Wi-Fi Direct peer discovery failed with code: $reasonCode")
                }
            })
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing permissions for Wi-Fi Direct discovery: ${e.message}")
        }
    }
}
