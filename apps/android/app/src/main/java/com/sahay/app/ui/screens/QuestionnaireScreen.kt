package com.sahay.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahay.app.ui.theme.SignalEmerald
import com.sahay.app.ui.theme.TechnicalFontFamily
import com.sahay.app.ui.theme.WarningAmber
import kotlinx.coroutines.delay

/**
 * Data holder for Triage Questionnaire responses.
 */
data class TriageData(
    val victimCount: String = "",
    val conditions: Set<String> = emptySet(),
    val notes: String = ""
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    modifier: Modifier = Modifier,
    onTriageSubmitted: (TriageData) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    // Step State: 0 = Victim Count, 1 = Condition Tags, 2 = Notes, 3 = Submitted
    var currentStep by remember { mutableIntStateOf(0) }
    var victimCount by remember { mutableStateOf("1 Person (Solo)") }
    var selectedConditions by remember { mutableStateOf(setOf<String>()) }
    var additionalNotes by remember { mutableStateOf("") }

    // 180-Second Unconscious Victim Safety Auto-Submit Timer
    var autoSubmitTimerSeconds by remember { mutableIntStateOf(180) }

    val haptic = LocalHapticFeedback.current

    // Safety Countdown Effect: Auto-submits partial triage input if user faints/loses consciousness
    LaunchedEffect(currentStep) {
        if (currentStep < 3) {
            while (autoSubmitTimerSeconds > 0) {
                delay(1000L)
                autoSubmitTimerSeconds--
            }
            // 180s Timeout reached -> Auto-submit whatever partial responses exist
            currentStep = 3
            onTriageSubmitted(TriageData(victimCount, selectedConditions, additionalNotes))
        }
    }

    // Sample options for Victim Count
    val victimCountOptions = listOf(
        "1 Person (Solo)",
        "2 – 5 People",
        "5+ People (Group)",
        "Unknown Count"
    )

    // Sample options for Conditions / Hazards
    val conditionOptions = listOf(
        "🩸 Medical / Severe Trauma",
        "🏗️ Trapped under Rubble",
        "🌊 Water / Flood Danger",
        "🔥 Fire / Heavy Smoke",
        "⚡ Electrical / Gas Hazard",
        "🍼 Infants / Children Present",
        "👵 Elderly / Mobility Impaired"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Top Header & Optional Badge Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "EMERGENCY TRIAGE",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = TechnicalFontFamily,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            TextButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDismiss()
                }
            ) {
                Text(
                    text = "SKIP / EXIT",
                    fontFamily = TechnicalFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Prominent Non-Mandatory Guidance Banner + 180s Unconscious Safety Timer
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SignalEmerald)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OPTIONAL — SOS alert is already active. Answering helps responders prioritize dispatches.",
                        fontSize = 11.sp,
                        fontFamily = TechnicalFontFamily,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        lineHeight = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (currentStep < 3) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Safety Timer",
                            tint = WarningAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val mins = autoSubmitTimerSeconds / 60
                        val secs = autoSubmitTimerSeconds % 60
                        val formattedTime = "${mins}:${if (secs < 10) "0" else ""}$secs"
                        Text(
                            text = "Safety Auto-Submit in $formattedTime (Protects unconscious victims)",
                            fontSize = 10.sp,
                            fontFamily = TechnicalFontFamily,
                            color = WarningAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Bar & Step Indicator
        if (currentStep < 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${currentStep + 1} of 3",
                    fontSize = 12.sp,
                    fontFamily = TechnicalFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = when (currentStep) {
                        0 -> "Victim Count"
                        1 -> "Hazard Tags"
                        else -> "Landmark Notes"
                    },
                    fontSize = 12.sp,
                    fontFamily = TechnicalFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (currentStep + 1) / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step Wizard Content with Horizontal Slide Animation
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> -width } + fadeOut())
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> width } + fadeOut())
                    }
                },
                label = "TriageStepTransition"
            ) { step ->
                when (step) {
                    0 -> Step1VictimCount(
                        selectedCount = victimCount,
                        options = victimCountOptions,
                        onOptionSelected = { count ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            victimCount = count
                            currentStep = 1 // Smooth auto-advance on tap
                        }
                    )
                    1 -> Step2ConditionTags(
                        selectedConditions = selectedConditions,
                        options = conditionOptions,
                        onToggleCondition = { condition ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedConditions = if (selectedConditions.contains(condition)) {
                                selectedConditions - condition
                            } else {
                                selectedConditions + condition
                            }
                        }
                    )
                    2 -> Step3LandmarkNotes(
                        notes = additionalNotes,
                        onNotesChanged = { additionalNotes = it }
                    )
                    3 -> StepSummarySubmitted(
                        triageData = TriageData(victimCount, selectedConditions, additionalNotes),
                        onDone = onDismiss
                    )
                }
            }
        }

        // Navigation Footer Buttons (Back / Next / Submit)
        if (currentStep < 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentStep--
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "BACK",
                            fontFamily = TechnicalFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (currentStep < 2) {
                            currentStep++
                        } else {
                            currentStep = 3 // Submit
                            onTriageSubmitted(TriageData(victimCount, selectedConditions, additionalNotes))
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (currentStep == 2) "SUBMIT TRIAGE" else "NEXT STEP",
                        fontFamily = TechnicalFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (currentStep == 2) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next or Submit",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Step 1: Victim Count Selection Card
 */
@Composable
private fun Step1VictimCount(
    selectedCount: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "How many victims need assistance?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap an option to select and auto-advance:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            options.forEach { option ->
                val isSelected = option == selectedCount
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onOptionSelected(option) }
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Step 2: Emergency Condition Tags Selection Card
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun Step2ConditionTags(
    selectedConditions: Set<String>,
    options: List<String>,
    onToggleCondition: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Select all conditions present:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap to toggle multiple tags:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { condition ->
                    val isSelected = selectedConditions.contains(condition)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleCondition(condition) },
                        label = {
                            Text(
                                text = condition,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Checked",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }
    }
}

/**
 * Step 3: Location Landmark Notes Text Input Card
 */
@Composable
private fun Step3LandmarkNotes(
    notes: String,
    onNotesChanged: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Landmarks or Additional Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Provide building floor, door color, or landmark details if safe to do so:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChanged,
                placeholder = {
                    Text(
                        text = "e.g., 2nd floor near blue water tank, 1 person unable to walk...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

/**
 * Step 4: Submission Summary Confirmation Card
 */
@Composable
private fun StepSummarySubmitted(
    triageData: TriageData,
    onDone: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Triage Submitted",
                tint = SignalEmerald,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Triage Summary Updated",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Your optional triage data has been attached to your SOS packet.",
                fontSize = 12.sp,
                fontFamily = TechnicalFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Victim Count: ${triageData.victimCount}",
                        fontSize = 12.sp,
                        fontFamily = TechnicalFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Conditions: ${if (triageData.conditions.isEmpty()) "None specified" else triageData.conditions.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontFamily = TechnicalFontFamily,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    if (triageData.notes.isNotBlank()) {
                        Text(
                            text = "Notes: ${triageData.notes}",
                            fontSize = 12.sp,
                            fontFamily = TechnicalFontFamily
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDone,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald)
            ) {
                Text(
                    text = "RETURN TO HOME",
                    fontFamily = TechnicalFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
