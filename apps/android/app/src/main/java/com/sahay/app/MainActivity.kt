package com.sahay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.components.NetworkMeshMode
import com.sahay.app.ui.components.SimulatedStatusBar
import com.sahay.app.ui.components.SosButton
import com.sahay.app.ui.navigation.SahayMainNavigation
import com.sahay.app.ui.responder.IncidentItem
import com.sahay.app.ui.responder.IncidentSeverity
import com.sahay.app.ui.responder.IncidentStatus
import com.sahay.app.ui.responder.SampleIncidents
import com.sahay.app.ui.screens.QuestionnaireScreen
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.SahayTheme
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.welcome.AppPersona
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import com.sahay.app.data.local.SahayDatabase
import com.sahay.app.data.local.SequenceManager
import com.sahay.app.data.local.entity.IncidentEntity
import com.sahay.app.security.KeystoreManager
import com.sahay.app.ui.viewmodel.CitizenViewModel
import com.sahay.app.ui.viewmodel.ResponderViewModel
import com.sahay.app.ui.viewmodel.SosStatusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SahayTheme {
                SahayAppRoot()
            }
        }
    }
}
fun IncidentEntity.toIncidentItem(): IncidentItem {
    val severityEnum = when (severity.uppercase()) {
        "CRITICAL" -> IncidentSeverity.P0_CRITICAL
        "HIGH" -> IncidentSeverity.P1_HIGH
        else -> IncidentSeverity.P2_MEDIUM
    }
    val statusEnum = try {
        IncidentStatus.valueOf(status.uppercase())
    } catch (e: Exception) {
        IncidentStatus.CREATED
    }
    val conditionsList = try {
        medicalConditionsJson.removeSurrounding("[", "]").split(",").map { it.trim().removeSurrounding("\"") }.filter { it.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }

    return IncidentItem(
        id = id,
        timestamp = "Just now",
        distanceKm = 0.1,
        meshHops = 1,
        severity = severityEnum,
        status = statusEnum,
        victimCount = "$victimCount Person(s)",
        hazards = conditionsList.ifEmpty { listOf("Emergency SOS") },
        landmark = landmark,
        isServerAcked = isSynced,
        assignedUnit = assignedUnit
    )
}

@Composable
fun SahayAppRoot() {
    val context = LocalContext.current

    // Initialize Room Database & Sequence Manager Singleton safely
    val database = remember {
        try {
            SahayDatabase.getInstance(context)
        } catch (e: Exception) {
            android.util.Log.e("SahayAppRoot", "Database init fallback: ${e.message}")
            null
        }
    }

    val sequenceManager = remember {
        database?.let {
            try {
                SequenceManager(
                    sequenceTrackerDao = it.sequenceTrackerDao(),
                    deviceId = KeystoreManager.getPublicKeyBase64().take(12)
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    // Initialize ViewModels safely
    val citizenViewModel = remember {
        database?.let { db ->
            sequenceManager?.let { seq ->
                try {
                    CitizenViewModel(
                        incidentDao = db.incidentDao(),
                        messageEnvelopeDao = db.messageEnvelopeDao(),
                        syncQueueDao = db.syncQueueDao(),
                        sequenceManager = seq
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    val sosStatusViewModel = remember {
        database?.let { db ->
            try {
                SosStatusViewModel(
                    incidentDao = db.incidentDao(),
                    ackReceiptDao = db.ackReceiptDao(),
                    syncQueueDao = db.syncQueueDao()
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    val responderViewModel = remember {
        database?.let { db ->
            sequenceManager?.let { seq ->
                try {
                    ResponderViewModel(
                        incidentDao = db.incidentDao(),
                        responderStatusDao = db.responderStatusDao(),
                        messageEnvelopeDao = db.messageEnvelopeDao(),
                        syncQueueDao = db.syncQueueDao(),
                        sequenceManager = seq
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    // Observe 100% REAL incidents directly from Room DB flow (Zero Mock Data!)
    val roomIncidents by database?.incidentDao()?.observeAllIncidents()?.collectAsState(initial = emptyList())
        ?: remember { mutableStateOf(emptyList()) }
    val realIncidentItems = roomIncidents.map { it.toIncidentItem() }

    var activePersona by remember { mutableStateOf(AppPersona.CITIZEN) }
    var responderId by remember { mutableStateOf("RESP-UNIT-ALPHA") }

    SahayMainNavigation(
        activePersona = activePersona,
        responderId = responderId,
        incidentsList = realIncidentItems,
        citizenViewModel = citizenViewModel,
        sosStatusViewModel = sosStatusViewModel,
        responderViewModel = responderViewModel,
        onUpdateIncidentStatus = { updatedIncident, _ ->
            responderViewModel?.claimIncident(
                incidentId = updatedIncident.id,
                responderId = responderId,
                unitName = responderId
            )
        },
        onSelectPersona = { persona, authId ->
            activePersona = persona
            if (authId != null) {
                responderId = authId
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SahayHomeScreen(
    activePersona: AppPersona = AppPersona.CITIZEN,
    citizenViewModel: CitizenViewModel? = null,
    onOpenWelcomeScreen: () -> Unit = {},
    onOpenStatusScreen: () -> Unit = {},
    onSwitchPersona: () -> Unit = {}
) {
    var networkMode by remember { mutableStateOf(NetworkMeshMode.OFFLINE_MESH) }
    var showQuestionnaireSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                SimulatedStatusBar(
                    networkMode = networkMode,
                    onCycleNetworkMode = {
                        networkMode = when (networkMode) {
                            NetworkMeshMode.OFFLINE_MESH -> NetworkMeshMode.SEARCHING
                            NetworkMeshMode.SEARCHING -> NetworkMeshMode.CLOUD_CONNECTED
                            NetworkMeshMode.CLOUD_CONNECTED -> NetworkMeshMode.OFFLINE_MESH
                        }
                    }
                )

                // Persona Banner & Offline Field Elevation Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (activePersona == AppPersona.CITIZEN) Icons.Default.Shield else Icons.Default.LocalHospital,
                                contentDescription = "Persona",
                                tint = if (activePersona == AppPersona.CITIZEN) SignalEmerald else ConnectivityBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activePersona == AppPersona.CITIZEN) "ROLE: CITIZEN EMERGENCY MODE" else "ROLE: FIELD RESPONDER MODE",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activePersona == AppPersona.CITIZEN) SignalEmerald else ConnectivityBlue
                            )
                        }

                        OutlinedButton(
                            onClick = onSwitchPersona,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ConnectivityBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ConnectivityBlue),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = "Elevate Role",
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ELEVATE ROLE",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // App Title & Tagline Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SAHAY",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "Resilient Offline Emergency Mesh",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = TechnicalFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Urgent 2-Step SOS Button Component
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SosButton(
                        onSosTriggered = {
                            // Execute instant (<1s) local commit to Room DB & Keystore envelope signing
                            citizenViewModel?.triggerSos()
                            showQuestionnaireSheet = true
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons Row: Triage, Status Tracker & Welcome Screen
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showQuestionnaireSheet = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = "Triage Icon",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "TRIAGE",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenStatusScreen,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Status Tracker Icon",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "STATUS",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenWelcomeScreen,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Welcome Info Icon",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "WELCOME",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bottom Footer Guidance
            Text(
                text = "Tap status bar above to simulate network modes",
                fontSize = 11.sp,
                fontFamily = TechnicalFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Optional Triage Questionnaire Bottom Sheet
        if (showQuestionnaireSheet) {
            ModalBottomSheet(
                onDismissRequest = { showQuestionnaireSheet = false },
                containerColor = MaterialTheme.colorScheme.background
            ) {
                QuestionnaireScreen(
                    onDismiss = { showQuestionnaireSheet = false },
                    onTriageSubmitted = { triageData ->
                        // Submit triage to CitizenViewModel & Room DB
                        citizenViewModel?.submitTriage(
                            victimCount = triageData.victimCount,
                            medicalConditions = triageData.conditions.toList(),
                            landmark = triageData.notes
                        )
                        showQuestionnaireSheet = false
                        onOpenStatusScreen()
                    }
                )
            }
        }
    }
}