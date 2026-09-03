package com.sahay.app

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun NetworkStatusView(
    networkStatus: NetworkStatus
) {
    Row {
        Text("Network: ")
        Text(
            when (networkStatus) {
                NetworkStatus.SEARCHING -> "Searching..."
                NetworkStatus.CONNECTED -> "Connected"
                NetworkStatus.MESH_AVAILABLE -> "Mesh Available"
            }
        )
    }
}