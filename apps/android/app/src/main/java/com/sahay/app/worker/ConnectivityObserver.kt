package com.sahay.app.worker

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectivityStatus {
    OFFLINE_MESH,
    SEARCHING_GATEWAY,
    CLOUD_CONNECTED
}

class ConnectivityObserver(context: Context) {
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _status = MutableStateFlow(ConnectivityStatus.OFFLINE_MESH)
    val status: StateFlow<ConnectivityStatus> = _status.asStateFlow()

    init {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _status.value = ConnectivityStatus.CLOUD_CONNECTED
            }

            override fun onLost(network: Network) {
                _status.value = ConnectivityStatus.OFFLINE_MESH
            }
        })
    }
}
