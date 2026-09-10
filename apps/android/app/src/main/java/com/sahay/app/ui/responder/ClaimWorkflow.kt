package com.sahay.app.ui.responder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.EmergencyRed
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClaimWorkflowScreen(
    incident: IncidentItem,
    responderId: String = "RESP-UNIT-ALPHA",
    onStatusUpdated: (IncidentItem, IncidentStatus) -> Unit,
    onBack: () -> Unit
) {
    var currentStatus by remember { mutableStateOf(incident.status) }
    var isClaimSigned by remember { mutableStateOf(incident.assignedUnit == responderId) }
    var isClaimingInProgress by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    val severityColor = when (incident.severity) {
        IncidentSeverity.P0_CRITICAL -> EmergencyRed
        IncidentSeverity.P1_HIGH -> WarningAmber
        IncidentSeverity.P2_MEDIUM -> ConnectivityBlue
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "INCIDENT DISPATCH & CLAIM",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "ID: ${incident.id} • Unit: $responderId",
                            fontFamily = TechnicalFontFamily,
                            fontSize = 10.sp,
                            color = ConnectivityBlue
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Header Incident Summary Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, severityColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = severityColor
                            ) {
                                Text(
                                    text = incident.severity.name.replace("_", " "),
                                    fontFamily = TechnicalFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Security",
                                    tint = SignalEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Ed25519 Signed",
                                    fontFamily = TechnicalFontFamily,
                                    fontSize = 10.sp,
                                    color = SignalEmerald
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = incident.landmark,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Hazard Tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            incident.hazards.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = "Victims",
                                    tint = severityColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = incident.victimCount,
                                    fontFamily = TechnicalFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = severityColor
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Distance",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${incident.distanceKm} km (${incident.meshHops} hops)",
                                    fontFamily = TechnicalFontFamily,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Interactive Status Transition Timeline Stepper
                Text(
                    text = "CLAIM STATUS TRANSITIONS",
                    fontFamily = TechnicalFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatusStepItem(
                            stepNumber = "1",
                            title = "ASSIGNED (Claim Intent Signed)",
                            subtitle = "Signed with Hardware Keystore Ed25519 key",
                            isCompleted = currentStatus.ordinal >= IncidentStatus.ASSIGNED.ordinal,
                            isCurrent = currentStatus == IncidentStatus.ASSIGNED,
                            onSelect = {
                                if (isClaimSigned) {
                                    currentStatus = IncidentStatus.ASSIGNED
                                    onStatusUpdated(incident, IncidentStatus.ASSIGNED)
                                }
                            }
                        )

                        StatusStepItem(
                            stepNumber = "2",
                            title = "EN ROUTE (Unit Travelling)",
                            subtitle = "Broadcasting dispatch alert backwards across mesh",
                            isCompleted = currentStatus.ordinal >= IncidentStatus.EN_ROUTE.ordinal,
                            isCurrent = currentStatus == IncidentStatus.EN_ROUTE,
                            onSelect = {
                                if (isClaimSigned) {
                                    currentStatus = IncidentStatus.EN_ROUTE
                                    onStatusUpdated(incident, IncidentStatus.EN_ROUTE)
                                }
                            }
                        )

                        StatusStepItem(
                            stepNumber = "3",
                            title = "ON SCENE (Responders Arrived)",
                            subtitle = "Medical & search operations active at site",
                            isCompleted = currentStatus.ordinal >= IncidentStatus.ON_SCENE.ordinal,
                            isCurrent = currentStatus == IncidentStatus.ON_SCENE,
                            onSelect = {
                                if (isClaimSigned) {
                                    currentStatus = IncidentStatus.ON_SCENE
                                    onStatusUpdated(incident, IncidentStatus.ON_SCENE)
                                }
                            }
                        )

                        StatusStepItem(
                            stepNumber = "4",
                            title = "RESOLVED (Victims Rescued & Safe)",
                            subtitle = "Incident closed and recorded in PostGIS ledger",
                            isCompleted = currentStatus.ordinal >= IncidentStatus.RESOLVED.ordinal,
                            isCurrent = currentStatus == IncidentStatus.RESOLVED,
                            onSelect = {
                                if (isClaimSigned) {
                                    currentStatus = IncidentStatus.RESOLVED
                                    onStatusUpdated(incident, IncidentStatus.RESOLVED)
                                }
                            }
                        )
                    }
                }

                // Reverse Delivery ACK Simulation Callout
                AnimatedVisibility(
                    visible = isClaimSigned,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = SignalEmerald.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Reverse ACK",
                                tint = SignalEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Reverse ACK Propagation Active",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SignalEmerald
                                )
                                Text(
                                    text = "Victim device automatically receives status update: 'Help En Route — $responderId'",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = TechnicalFontFamily,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isClaimSigned) {
                    Button(
                        onClick = {
                            isClaimSigned = true
                            currentStatus = IncidentStatus.ASSIGNED
                            onStatusUpdated(incident, IncidentStatus.ASSIGNED)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ConnectivityBlue)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Sign",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SIGN & CLAIM INCIDENT (OFFLINE INTENT)",
                                fontFamily = TechnicalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            val nextStatus = when (currentStatus) {
                                IncidentStatus.CREATED, IncidentStatus.TRIAGED, IncidentStatus.ASSIGNED -> IncidentStatus.EN_ROUTE
                                IncidentStatus.EN_ROUTE -> IncidentStatus.ON_SCENE
                                IncidentStatus.ON_SCENE -> IncidentStatus.RESOLVED
                                IncidentStatus.RESOLVED -> IncidentStatus.RESOLVED
                            }
                            currentStatus = nextStatus
                            onStatusUpdated(incident, nextStatus)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentStatus == IncidentStatus.RESOLVED) SignalEmerald else ConnectivityBlue
                        )
                    ) {
                        Text(
                            text = when (currentStatus) {
                                IncidentStatus.ASSIGNED -> "ADVANCE STATUS TO: EN ROUTE"
                                IncidentStatus.EN_ROUTE -> "ADVANCE STATUS TO: ON SCENE"
                                IncidentStatus.ON_SCENE -> "ADVANCE STATUS TO: RESOLVED"
                                else -> "INCIDENT FULLY RESOLVED"
                            },
                            fontFamily = TechnicalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "BACK TO INBOX",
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
fun StatusStepItem(
    stepNumber: String,
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isCurrent: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> SignalEmerald
                        isCurrent -> ConnectivityBlue
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Done",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    fontFamily = TechnicalFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                color = if (isCompleted) SignalEmerald else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = TechnicalFontFamily,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
