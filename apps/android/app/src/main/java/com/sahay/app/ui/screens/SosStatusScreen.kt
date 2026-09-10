package com.sahay.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily

/**
 * Stage enum representing the 4 real-time status levels of an emergency SOS packet.
 */
enum class SosStage {
    LOCAL_COMMIT,       // Stage 1: Saved in Room DB (<1s)
    MESH_HOP_RELAY,     // Stage 2: Transferred to nearby BLE nodes
    GATEWAY_SERVER_ACK, // Stage 3: Received by Gateway & Server ACK generated
    HELP_EN_ROUTE       // Stage 4: Responder Unit Claimed & En Route
}

/**
 * SOS Hop Relay & Dispatch Status Tracker Screen (`SosStatusScreen.kt`).
 *
 * Features:
 * - Real-time 4-stage visual timeline tracking Local Commit ➔ Mesh Hop Relays ➔ Gateway Sync & Server ACK ➔ Responder Dispatch.
 * - Minimal mesh link metrics bento (Target node ID, hop count, signal RSSI -dBm, queue status).
 * - Interactive stage simulation controller for visual testing.
 */
@Composable
fun SosStatusScreen(
    modifier: Modifier = Modifier,
    incidentId: String = "INC-8942-X",
    onBackToEmergency: () -> Unit = {}
) {
    var currentStageIndex by remember { mutableIntStateOf(1) } // 0: Commit, 1: Hop, 2: Gateway, 3: Responder
    val emerald = SignalEmerald
    val blue = ConnectivityBlue

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Section ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SOS HOP & DISPATCH STATUS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Incident ID: $incidentId",
                    fontFamily = TechnicalFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedButton(
                onClick = onBackToEmergency,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "BACK",
                    fontFamily = TechnicalFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // --- Active Dispatch Alert Banner (Visible when Stage 4 is reached) ---
        AnimatedVisibility(
            visible = currentStageIndex >= 3,
            enter = fadeIn() + expandVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F2D1F)
                ),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, emerald)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(emerald.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = "Help En Route",
                            tint = emerald,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "HELP IS EN ROUTE!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = emerald
                        )
                        Text(
                            text = "Responder Unit Alpha claimed your alert — ETA ~12 mins",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // --- 4-Stage Real-Time Timeline Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "DELIVERY & RELAY TIMELINE",
                    fontFamily = TechnicalFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Timeline Item 1: Local Commit
                TimelineRowItem(
                    isCompleted = currentStageIndex >= 0,
                    isActive = currentStageIndex == 0,
                    stepNumber = "1",
                    title = "Local SOS Commit (<1s)",
                    subtitle = "Saved & signed in phone hardware Keystore / Room DB",
                    timestamp = "14:30:12",
                    icon = Icons.Default.Storage,
                    accentColor = emerald
                )

                // Timeline Item 2: Mesh Hop Relays
                TimelineRowItem(
                    isCompleted = currentStageIndex >= 1,
                    isActive = currentStageIndex == 1,
                    stepNumber = "2",
                    title = "Mesh Hop Relays (2 Hops)",
                    subtitle = "Relayed to 2 nearby devices (NODE-84A2 & NODE-39F1)",
                    timestamp = "14:31:05",
                    icon = Icons.Default.Router,
                    accentColor = emerald
                )

                // Timeline Item 3: Gateway Sync & Server ACK
                TimelineRowItem(
                    isCompleted = currentStageIndex >= 2,
                    isActive = currentStageIndex == 2,
                    stepNumber = "3",
                    title = "Gateway Sync & Server ACK",
                    subtitle = "Uploaded via Gateway Node — Receipt #ACK-9021",
                    timestamp = "14:32:40",
                    icon = Icons.Default.CloudDone,
                    accentColor = blue
                )

                // Timeline Item 4: Help En Route
                TimelineRowItem(
                    isCompleted = currentStageIndex >= 3,
                    isActive = currentStageIndex == 3,
                    stepNumber = "4",
                    title = "Responder Dispatch Notification",
                    subtitle = "Responder Unit Alpha en route (ETA ~12m)",
                    timestamp = "14:35:10",
                    icon = Icons.Default.LocalHospital,
                    accentColor = emerald
                )
            }
        }

        // --- Mesh Link Metrics Bento Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ACTIVE MESH METRICS",
                    fontFamily = TechnicalFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricPill(label = "TARGET NODE", value = "NODE-84A2")
                    MetricPill(label = "SIGNAL (RSSI)", value = "-64 dBm")
                    MetricPill(label = "SPEED", value = "2.4 Mbps")
                }
            }
        }

        // --- Simulation Controller (For Visual Testing) ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "TESTING SIMULATOR",
                    fontFamily = TechnicalFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        currentStageIndex = (currentStageIndex + 1) % 4
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Simulate Stage",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ADVANCE STAGE (${currentStageIndex + 1} / 4)",
                        fontFamily = TechnicalFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineRowItem(
    isCompleted: Boolean,
    isActive: Boolean,
    stepNumber: String,
    title: String,
    subtitle: String,
    timestamp: String,
    icon: ImageVector,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Status Dot / Checkmark Icon
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> accentColor.copy(alpha = 0.2f)
                        isActive -> accentColor.copy(alpha = 0.15f)
                        else -> Color.Gray.copy(alpha = 0.1f)
                    }
                )
                .border(
                    width = 1.dp,
                    color = when {
                        isCompleted -> accentColor
                        isActive -> accentColor
                        else -> Color.Gray.copy(alpha = 0.4f)
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Text(
                    text = timestamp,
                    fontFamily = TechnicalFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontFamily = TechnicalFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = TechnicalFontFamily,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
