package com.sahay.app

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun NetworkSimulator (
    networkStatus: NetworkStatus,
    onNetworkchange: () -> Unit
) {
    NetworkStatusView (networkStatus)

    Button(
        onClick = onNetworkchange
    ) {
        Text("Simulate Network")
    }
}