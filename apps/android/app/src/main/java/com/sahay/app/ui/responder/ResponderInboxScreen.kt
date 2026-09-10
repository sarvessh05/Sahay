package com.sahay.app.ui.responder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.EmergencyRed
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber

/**
 * Data model representing a field emergency incident in responder inbox.
 */
enum class IncidentSeverity {
    P0_CRITICAL,
    P1_HIGH,
    P2_MEDIUM
}

enum class IncidentStatus {
    CREATED,
    TRIAGED,
    ASSIGNED,
    EN_ROUTE,
    ON_SCENE,
    RESOLVED
}

data class IncidentItem(
    val id: String,
    val timestamp: String,
    val distanceKm: Double,
    val meshHops: Int,
    val severity: IncidentSeverity,
    val status: IncidentStatus,
    val victimCount: String,
    val hazards: List<String>,
    val landmark: String,
    val isServerAcked: Boolean,
    val assignedUnit: String? = null
)

val SampleIncidents = emptyList<IncidentItem>()

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResponderInboxScreen(
    responderId: String = "RESP-UNIT-ALPHA",
    incidentsList: List<IncidentItem> = emptyList(),
    onSelectIncident: (IncidentItem) -> Unit,
    onSwitchToCitizenMode: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var incidentsList by remember { mutableStateOf(incidentsList) }

    val tabs = listOf("ALL (${incidentsList.size})", "CRITICAL P0", "MY DISPATCHES", "NEARBY (<1km)")

    // Filtered list logic
    val filteredIncidents = incidentsList.filter { incident ->
        val matchesTab = when (selectedTab) {
            1 -> incident.severity == IncidentSeverity.P0_CRITICAL
            2 -> incident.assignedUnit == responderId
            3 -> incident.distanceKm < 1.0
            else -> true
        }
        val matchesSearch = searchQuery.isEmpty() ||
                incident.id.contains(searchQuery, ignoreCase = true) ||
                incident.landmark.contains(searchQuery, ignoreCase = true) ||
                incident.hazards.any { it.contains(searchQuery, ignoreCase = true) }

        matchesTab && matchesSearch
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 2.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ConnectivityBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = "Responder Logo",
                                    tint = ConnectivityBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "RESPONDER INBOX",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Unit ID: $responderId • Active Mesh",
                                    fontFamily = TechnicalFontFamily,
                                    fontSize = 10.sp,
                                    color = ConnectivityBlue
                                )
                            }
                        }

                        // Citizen Switch Button
                        OutlinedButton(
                            onClick = onSwitchToCitizenMode,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SignalEmerald),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalEmerald),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Citizen Mode",
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CITIZEN SOS",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Search Input Box
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search incident ID, landmark or tag...",
                                fontSize = 12.sp,
                                fontFamily = TechnicalFontFamily
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ConnectivityBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .height(48.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Scrollable Filter Tabs
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        edgePadding = 16.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = ConnectivityBlue
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontFamily = TechnicalFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INCIDENTS SORTED BY PROXIMITY",
                        fontFamily = TechnicalFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Sync",
                            tint = SignalEmerald,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Live Mesh Sync",
                            fontFamily = TechnicalFontFamily,
                            fontSize = 10.sp,
                            color = SignalEmerald
                        )
                    }
                }
            }

            if (filteredIncidents.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "No Incidents",
                                tint = SignalEmerald,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Incidents Found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "All clear or try clearing filters.",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = TechnicalFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredIncidents, key = { it.id }) { incident ->
                    IncidentCardItem(
                        incident = incident,
                        isAssignedToMe = incident.assignedUnit == responderId,
                        onClick = { onSelectIncident(incident) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IncidentCardItem(
    incident: IncidentItem,
    isAssignedToMe: Boolean,
    onClick: () -> Unit
) {
    val severityColor = when (incident.severity) {
        IncidentSeverity.P0_CRITICAL -> EmergencyRed
        IncidentSeverity.P1_HIGH -> WarningAmber
        IncidentSeverity.P2_MEDIUM -> ConnectivityBlue
    }

    val statusBgColor = when (incident.status) {
        IncidentStatus.CREATED -> MaterialTheme.colorScheme.surfaceVariant
        IncidentStatus.TRIAGED -> WarningAmber.copy(alpha = 0.2f)
        IncidentStatus.ASSIGNED -> ConnectivityBlue.copy(alpha = 0.2f)
        IncidentStatus.EN_ROUTE -> ConnectivityBlue.copy(alpha = 0.3f)
        IncidentStatus.ON_SCENE -> SignalEmerald.copy(alpha = 0.2f)
        IncidentStatus.RESOLVED -> SignalEmerald.copy(alpha = 0.4f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAssignedToMe) ConnectivityBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isAssignedToMe) 2.dp else 1.dp,
            color = if (isAssignedToMe) ConnectivityBlue else severityColor.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Incident ID, Severity Badge, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = severityColor
                    ) {
                        Text(
                            text = when (incident.severity) {
                                IncidentSeverity.P0_CRITICAL -> "P0 CRITICAL"
                                IncidentSeverity.P1_HIGH -> "P1 HIGH"
                                IncidentSeverity.P2_MEDIUM -> "P2 MEDIUM"
                            },
                            fontFamily = TechnicalFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = incident.id,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = TechnicalFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Status Tag Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusBgColor
                ) {
                    Text(
                        text = incident.status.name,
                        fontFamily = TechnicalFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Landmark Description
            Text(
                text = incident.landmark,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Hazard Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                incident.hazards.forEach { hazard ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = hazard,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Meta Info Row: Victim Count, Proximity, Hops & ACK status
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

                    Spacer(modifier = Modifier.width(12.dp))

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

                // Action Callout Button
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAssignedToMe) SignalEmerald else ConnectivityBlue
                    ),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = if (isAssignedToMe) "MANAGE CLAIM" else "CLAIM INCIDENT",
                        fontFamily = TechnicalFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
