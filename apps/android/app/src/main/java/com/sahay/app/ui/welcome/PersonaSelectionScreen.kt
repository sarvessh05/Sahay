package com.sahay.app.ui.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.ConnectivityBlue
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber

/**
 * Sahay App Personas:
 * CITIZEN: Instant zero-auth SOS access & non-mandatory triage.
 * RESPONDER: Authenticated profile for search & rescue personnel, triage inbox & signed claims.
 */
enum class AppPersona {
    CITIZEN,
    RESPONDER
}

@Composable
fun PersonaSelectionScreen(
    onSelectPersona: (AppPersona, responderId: String?) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var selectedPersona by remember { mutableStateOf(AppPersona.CITIZEN) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var pinCode by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var authenticatedBadge by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Pulse animation for selection indicators
    val infiniteTransition = rememberInfiniteTransition(label = "PersonaPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            ) {
                // Tactical Tag Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ConnectivityBlue.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, ConnectivityBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ConnectivityBlue.copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FIRST-LAUNCH PERSONA SETUP",
                            fontFamily = TechnicalFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ConnectivityBlue
                        )
                    }
                }

                Text(
                    text = "SELECT YOUR ROLE",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Single unified APK. Switch roles offline during active disasters.",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = TechnicalFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Role Selection Cards
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Card 1: Citizen Mode
                PersonaCard(
                    title = "Citizen Emergency Mode",
                    badgeText = "ZERO-AUTH • INSTANT SOS",
                    icon = Icons.Default.Shield,
                    accentColor = SignalEmerald,
                    isSelected = selectedPersona == AppPersona.CITIZEN,
                    features = listOf(
                        "Instant <1s local SOS commit & mesh broadcast",
                        "Non-compulsory 3-step triage questionnaire wizard",
                        "Real-time SOS Hop Relay & Dispatch timeline tracker",
                        "Zero internet or registration required"
                    ),
                    onSelect = {
                        selectedPersona = AppPersona.CITIZEN
                    }
                )

                // Card 2: Responder Mode
                PersonaCard(
                    title = "Field Responder Mode",
                    badgeText = "AUTHENTICATED • INBOX & DISPATCH",
                    icon = Icons.Default.Badge,
                    accentColor = ConnectivityBlue,
                    isSelected = selectedPersona == AppPersona.RESPONDER,
                    features = listOf(
                        "Live spatial incident inbox sorted by proximity & P0/P1 severity",
                        "Offline signed claim intents (Hardware Keystore Ed25519)",
                        "Atomic claim conflict resolution & status updates",
                        "Automatic reverse ACK dispatch propagation to victims"
                    ),
                    onSelect = {
                        selectedPersona = AppPersona.RESPONDER
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Offline Field Elevation Notice Box
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Field Elevation Info",
                        tint = WarningAmber,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Offline Field Elevation Feature",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "During natural disasters, off-duty emergency personnel or community volunteers can elevate from Citizen to Responder Mode on the spot in Settings without internet connection.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Confirm Button Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        if (selectedPersona == AppPersona.CITIZEN) {
                            onSelectPersona(AppPersona.CITIZEN, null)
                        } else {
                            // Prompt for Responder PIN / Authentication
                            showAuthDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedPersona == AppPersona.CITIZEN) SignalEmerald else ConnectivityBlue
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (selectedPersona == AppPersona.CITIZEN) "ENTER CITIZEN SOS MODE" else "AUTHENTICATE RESPONDER",
                            fontFamily = TechnicalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Proceed",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (onBack != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onBack) {
                        Text(
                            text = "BACK TO HOMESCREEN",
                            fontFamily = TechnicalFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Responder Authentication Modal Dialog
        if (showAuthDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAuthDialog = false
                    pinError = null
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Auth Icon",
                            tint = ConnectivityBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Responder Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Enter your 4-digit Field Responder PIN or scan QR credentials (Default PIN: 7788)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = {
                                if (it.length <= 6) {
                                    pinCode = it
                                    pinError = null
                                }
                            },
                            label = { Text("4-Digit Security PIN", fontFamily = TechnicalFontFamily) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            isError = pinError != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ConnectivityBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "PIN Icon",
                                    tint = ConnectivityBlue
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (pinError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pinError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontFamily = TechnicalFontFamily
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // QR Scanner Sim Button
                        OutlinedButton(
                            onClick = {
                                pinCode = "7788"
                                pinError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan QR",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SIMULATE QR CREDENTIAL SCAN",
                                fontFamily = TechnicalFontFamily,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (pinCode == "7788" || pinCode.length >= 4) {
                                showAuthDialog = false
                                onSelectPersona(AppPersona.RESPONDER, "RESP-UNIT-ALPHA")
                            } else {
                                pinError = "Invalid PIN code. Try 7788"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ConnectivityBlue)
                    ) {
                        Text("AUTHENTICATE & LOG IN", fontFamily = TechnicalFontFamily, fontSize = 11.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAuthDialog = false }) {
                        Text("CANCEL", fontFamily = TechnicalFontFamily, fontSize = 11.sp)
                    }
                }
            )
        }
    }
}

@Composable
fun PersonaCard(
    title: String,
    badgeText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    features: List<String>,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = badgeText,
                            fontFamily = TechnicalFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }

                // Selected Checkmark Radio Ring
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) accentColor else Color.Transparent)
                        .border(
                            1.5.dp,
                            if (isSelected) accentColor else MaterialTheme.colorScheme.outline,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bullet Feature Highlights
            features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
