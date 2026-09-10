package com.sahay.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.components.SosButton
import com.sahay.app.ui.responder.ClaimWorkflowScreen
import com.sahay.app.ui.responder.IncidentItem
import com.sahay.app.ui.responder.IncidentStatus
import com.sahay.app.ui.responder.ResponderInboxScreen
import com.sahay.app.ui.screens.SosStatusScreen
import com.sahay.app.ui.screens.WelcomeScreen
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.EmergencyRed
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber
import com.sahay.app.ui.welcome.AppPersona
import com.sahay.app.ui.welcome.PersonaSelectionScreen
import com.sahay.app.ui.viewmodel.CitizenViewModel
import com.sahay.app.ui.viewmodel.ResponderViewModel
import com.sahay.app.ui.viewmodel.SosStatusViewModel

/**
 * Screen Navigation Destinations
 */
enum class NavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val requiresResponder: Boolean = false
) {
    CITIZEN_SOS("emergency_sos", "SOS Emergency", Icons.Default.Shield, requiresResponder = false),
    MESH_READINESS("mesh_readiness", "Mesh Ready", Icons.Default.Hub, requiresResponder = false),
    SOS_STATUS("sos_status", "Status Tracker", Icons.Default.Timeline, requiresResponder = false),
    MESH_DIAGNOSTICS("mesh_diagnostics", "Diagnostics", Icons.Default.Warning, requiresResponder = false),
    RESPONDER_INBOX("responder_inbox", "Responder Inbox", Icons.Default.LocalHospital, requiresResponder = true)
}

@Composable
fun SahayMainNavigation(
    activePersona: AppPersona,
    responderId: String,
    incidentsList: List<IncidentItem>,
    citizenViewModel: CitizenViewModel? = null,
    sosStatusViewModel: SosStatusViewModel? = null,
    responderViewModel: ResponderViewModel? = null,
    onUpdateIncidentStatus: (IncidentItem, IncidentStatus) -> Unit,
    onSelectPersona: (AppPersona, String?) -> Unit
) {
    var currentDestination by remember { mutableStateOf(NavDestination.CITIZEN_SOS) }
    var selectedIncident by remember { mutableStateOf<IncidentItem?>(null) }
    var isPersonaSetupVisible by remember { mutableStateOf(false) }
    var quickSosTriggered by remember { mutableStateOf(false) }

    // Filter available navigation items based on active role
    // Citizens ONLY see SOS, Mesh Readiness, and Status Tracker.
    // Responders see ALL tabs including Responder Inbox + SOS Emergency (because responders are human and may need rescuing).
    val navigationItems = NavDestination.entries.filter { destination ->
        if (destination.requiresResponder) {
            activePersona == AppPersona.RESPONDER
        } else {
            true
        }
    }

    // Pulse animation for persistent SOS FAB
    val infiniteTransition = rememberInfiniteTransition(label = "SosFabPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (isPersonaSetupVisible) {
            PersonaSelectionScreen(
                onSelectPersona = { persona, id ->
                    onSelectPersona(persona, id)
                    isPersonaSetupVisible = false
                    if (persona == AppPersona.RESPONDER) {
                        currentDestination = NavDestination.RESPONDER_INBOX
                    }
                },
                onBack = { isPersonaSetupVisible = false }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        navigationItems.forEach { destination ->
                            val isSelected = currentDestination == destination
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    selectedIncident = null
                                    currentDestination = destination
                                },
                                icon = {
                                    if (destination == NavDestination.RESPONDER_INBOX) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = EmergencyRed) {
                                                    Text(
                                                        text = "${incidentsList.count { it.status == IncidentStatus.CREATED || it.status == IncidentStatus.TRIAGED }}",
                                                        fontFamily = TechnicalFontFamily,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = destination.icon,
                                                contentDescription = destination.title
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.title
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = destination.title,
                                        fontFamily = TechnicalFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (destination == NavDestination.RESPONDER_INBOX) ConnectivityBlue else SignalEmerald,
                                    selectedTextColor = if (destination == NavDestination.RESPONDER_INBOX) ConnectivityBlue else SignalEmerald,
                                    indicatorColor = if (destination == NavDestination.RESPONDER_INBOX) ConnectivityBlue.copy(alpha = 0.15f) else SignalEmerald.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                },
                floatingActionButton = {
                    // Persistent Floating SOS Action Button Overlay
                    // Visible on secondary screens (Mesh Readiness, Status Tracker, Responder Inbox, Claim Workflow)
                    // Allows both citizens and responders to trigger SOS in <1s from any screen!
                    if (currentDestination != NavDestination.CITIZEN_SOS || selectedIncident != null) {
                        FloatingActionButton(
                            onClick = {
                                selectedIncident = null
                                currentDestination = NavDestination.CITIZEN_SOS
                            },
                            containerColor = EmergencyRed,
                            contentColor = Color.White,
                            shape = CircleShape,
                            elevation = FloatingActionButtonDefaults.elevation(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = pulseAlpha))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = "Quick SOS Overlay",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SOS",
                                    fontFamily = TechnicalFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (selectedIncident != null) {
                        // Claim Workflow Detail Screen
                        ClaimWorkflowScreen(
                            incident = selectedIncident!!,
                            responderId = responderId,
                            onStatusUpdated = { updatedIncident, newStatus ->
                                onUpdateIncidentStatus(updatedIncident, newStatus)
                            },
                            onBack = { selectedIncident = null }
                        )
                    } else {
                        when (currentDestination) {
                            NavDestination.CITIZEN_SOS -> {
                                com.sahay.app.SahayHomeScreen(
                                    activePersona = activePersona,
                                    citizenViewModel = citizenViewModel,
                                    onOpenWelcomeScreen = { currentDestination = NavDestination.MESH_READINESS },
                                    onOpenStatusScreen = { currentDestination = NavDestination.SOS_STATUS },
                                    onSwitchPersona = { isPersonaSetupVisible = true }
                                )
                            }
                            NavDestination.MESH_READINESS -> {
                                WelcomeScreen(
                                    onGetStarted = { currentDestination = NavDestination.CITIZEN_SOS }
                                )
                            }
                            NavDestination.SOS_STATUS -> {
                                SosStatusScreen(
                                    onBackToEmergency = { currentDestination = NavDestination.CITIZEN_SOS }
                                )
                            }
                            NavDestination.MESH_DIAGNOSTICS -> {
                                com.sahay.app.ui.diagnostics.MeshDiagnosticsScreen(
                                    onBack = { currentDestination = NavDestination.CITIZEN_SOS }
                                )
                            }
                            NavDestination.RESPONDER_INBOX -> {
                                ResponderInboxScreen(
                                    responderId = responderId,
                                    incidentsList = incidentsList,
                                    onSelectIncident = { incident ->
                                        selectedIncident = incident
                                    },
                                    onSwitchToCitizenMode = {
                                        onSelectPersona(AppPersona.CITIZEN, null)
                                        currentDestination = NavDestination.CITIZEN_SOS
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
