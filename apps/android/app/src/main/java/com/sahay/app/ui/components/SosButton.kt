package com.sahay.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.EmergencyRed
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber
import kotlinx.coroutines.delay

/**
 * Represents the 3 states of the Sahay 2-Step Anti-Misclick Emergency SOS Button.
 */
enum class SosButtonState {
    IDLE,        // Step 0: Ready state ("SEND SOS")
    ARMED,       // Step 1: Armed state ("TAP AGAIN TO CONFIRM SOS" - 5s countdown)
    COMMITTED    // Step 2: Emergency committed state ("SOS COMMITTED")
}

@Composable
fun SosButton(
    modifier: Modifier = Modifier,
    onSosTriggered: () -> Unit = {},
    onSosCancelled: () -> Unit = {}
) {
    // Component State
    var sosState by remember { mutableStateOf(SosButtonState.IDLE) }
    var countdownSeconds by remember { mutableIntStateOf(5) }

    // Haptic Feedback handle to trigger phone vibration on tap
    val haptic = LocalHapticFeedback.current

    // Infinite transition for the pulsing radar ring effect
    val infiniteTransition = rememberInfiniteTransition(label = "SosPulseAnimation")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    // Smooth button scale animation when state changes
    val buttonScale by animateFloatAsState(
        targetValue = if (sosState == SosButtonState.ARMED) 1.08f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "ButtonStateScale"
    )

    // Auto-cancel countdown timer when state is ARMED
    LaunchedEffect(sosState) {
        if (sosState == SosButtonState.ARMED) {
            countdownSeconds = 5
            while (countdownSeconds > 0) {
                delay(1000L)
                countdownSeconds--
            }
            // Timeout reached without 2nd tap -> Safety auto-cancel back to IDLE
            sosState = SosButtonState.IDLE
            onSosCancelled()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Outer Pulsing Radar Ring (Visible when IDLE or ARMED)
            if (sosState != SosButtonState.COMMITTED) {
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            if (sosState == SosButtonState.ARMED)
                                WarningAmber.copy(alpha = 0.25f)
                            else
                                EmergencyRed.copy(alpha = 0.15f)
                        )
                )
            }

            // Central SOS Emergency Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .scale(buttonScale)
                    .clip(CircleShape)
                    .background(
                        when (sosState) {
                            SosButtonState.IDLE -> EmergencyRed
                            SosButtonState.ARMED -> WarningAmber
                            SosButtonState.COMMITTED -> SignalEmerald
                        }
                    )
                    .border(
                        width = 4.dp,
                        color = Color.White.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        when (sosState) {
                            SosButtonState.IDLE -> {
                                // Step 1: First Tap -> Arm the button & vibrate phone
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sosState = SosButtonState.ARMED
                            }
                            SosButtonState.ARMED -> {
                                // Step 2: Second Tap -> Confirm SOS & vibrate phone strongly
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                sosState = SosButtonState.COMMITTED
                                onSosTriggered()
                            }
                            SosButtonState.COMMITTED -> {
                                // Already committed -> Tapping does nothing or displays status
                            }
                        }
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(8.dp)
                ) {
                    when (sosState) {
                        SosButtonState.IDLE -> {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Emergency SOS Icon",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SOS",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "TAP TO ARM",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 10.sp,
                                fontFamily = TechnicalFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        SosButtonState.ARMED -> {
                            Text(
                                text = "CONFIRM",
                                color = Color.Black,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "TAP AGAIN",
                                color = Color.Black.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Auto-cancel: ${countdownSeconds}s",
                                color = Color.Black.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontFamily = TechnicalFontFamily
                            )
                        }
                        SosButtonState.COMMITTED -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "SOS Committed",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "COMMITTED",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "MESH RELAY ON",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 9.sp,
                                fontFamily = TechnicalFontFamily
                            )
                        }
                    }
                }
            }
        }

        // Subtitle Guidance & Secondary Cancel Button
        when (sosState) {
            SosButtonState.IDLE -> {
                Text(
                    text = "Requires 2-step tap confirmation to prevent accidental triggering",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontFamily = TechnicalFontFamily,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
            SosButtonState.ARMED -> {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        sosState = SosButtonState.IDLE
                        onSosCancelled()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel SOS",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CANCEL EMERGENCY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = TechnicalFontFamily
                    )
                    }
            }
            SosButtonState.COMMITTED -> {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        sosState = SosButtonState.IDLE
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(
                        text = "RESET PROTOTYPE SIMULATION",
                        fontSize = 11.sp,
                        fontFamily = TechnicalFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
