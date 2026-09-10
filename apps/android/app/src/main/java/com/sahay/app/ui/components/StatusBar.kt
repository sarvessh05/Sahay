package com.sahay.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber

/**
 * Represents the network simulation states of Sahay DTN engine.
 */
enum class NetworkMeshMode {
    OFFLINE_MESH,      // BLE Baseline P2P Store-Carry-Forward (Zero Internet)
    SEARCHING,         // Scanning for opportunistic gateways or cell towers
    CLOUD_CONNECTED    // Gateway connection active (Direct Supabase sync)
}

@Composable
fun SimulatedStatusBar(
    modifier: Modifier = Modifier,
    networkMode: NetworkMeshMode = NetworkMeshMode.OFFLINE_MESH,
    onCycleNetworkMode: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    val bannerColor by animateColorAsState(
        targetValue = when (networkMode) {
            NetworkMeshMode.OFFLINE_MESH -> SignalEmerald
            NetworkMeshMode.SEARCHING -> WarningAmber
            NetworkMeshMode.CLOUD_CONNECTED -> ConnectivityBlue
        },
        animationSpec = tween(durationMillis = 400),
        label = "BannerColorAnimation"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCycleNetworkMode()
            },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = bannerColor.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Animated Status Indicator Icon & Pulse Dot
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(bannerColor)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when (networkMode) {
                                NetworkMeshMode.OFFLINE_MESH -> "OFFLINE MESH ACTIVE"
                                NetworkMeshMode.SEARCHING -> "SEARCHING GATEWAY"
                                NetworkMeshMode.CLOUD_CONNECTED -> "CLOUD CONNECTED"
                            },
                            fontFamily = TechnicalFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = bannerColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = when (networkMode) {
                                NetworkMeshMode.OFFLINE_MESH -> Icons.Default.Sensors
                                NetworkMeshMode.SEARCHING -> Icons.Default.Radar
                                NetworkMeshMode.CLOUD_CONNECTED -> Icons.Default.CloudDone
                            },
                            contentDescription = "Network Status Icon",
                            tint = bannerColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Text(
                        text = when (networkMode) {
                            NetworkMeshMode.OFFLINE_MESH -> "BLE/Wi-Fi Peer Hop Active (Zero Internet)"
                            NetworkMeshMode.SEARCHING -> "Scanning for Cell / Gateway Node..."
                            NetworkMeshMode.CLOUD_CONNECTED -> "Gateway Linked -> Syncing Supabase DB"
                        },
                        fontSize = 10.sp,
                        fontFamily = TechnicalFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interactive Simulator Pill Tag
            Surface(
                color = bannerColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "TOGGLE",
                    fontFamily = TechnicalFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = bannerColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
