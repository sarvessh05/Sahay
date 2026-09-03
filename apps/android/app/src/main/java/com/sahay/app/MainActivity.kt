package com.sahay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahay.app.ui.theme.SahayTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SahayTheme {
                SahayHomeScreen()
            }
        }
    }
}

@Composable
fun SahayHomeScreen() {
    var sosSent by remember {
        mutableStateOf(false)
    }

    var networkStatus by remember {
        mutableStateOf(NetworkStatus.SEARCHING)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SAHAY",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Emergency Communication",
            fontSize = 16.sp
        )
        Text(
            text = "Stay Connected"
        )
        Text("When Network Fails")

        Button(
            onClick = {
                sosSent = !sosSent
            }

        ) {
            if (sosSent) {
                Text("SOS Sent!")
            }
            else {
                Text("Send SOS")
            }
        }

        NetworkSimulator(
            networkStatus = networkStatus,
            onNetworkchange = {
                networkStatus = when (networkStatus) {
                    NetworkStatus.SEARCHING -> NetworkStatus.CONNECTED
                    NetworkStatus.CONNECTED -> NetworkStatus.MESH_AVAILABLE
                    NetworkStatus.MESH_AVAILABLE -> NetworkStatus.SEARCHING
                }
            }
        )
    }
}