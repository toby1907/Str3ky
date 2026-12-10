package com.toby1907.str3ky.ui.session

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.toby1907.str3ky.R
import com.toby1907.str3ky.ui.nav.SESSION_SCREEN

private val SetupGold = Color(0xFFD9C76F)
private val SetupGoldSoft = Color(0xFFF3E49D)
private val SetupInk = Color(0xFF15130B)
private val SetupCard = Color(0xFF211F16)
private val SetupSubtle = Color(0xFF17150E)
private val SetupGreen = Color(0xFF6EE7B7)

private val SessionPresets = listOf(15, 25, 30, 45, 60, 90, 120)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSettingsScreen(nav: NavHostController) {
    val viewModel: FocusSessionViewModel = hiltViewModel()
    val timerMinutes = viewModel.timerValue.value
    val numSessions = viewModel.numSessions.intValue
    val numBreaks = viewModel.numBreaks.intValue
    val blockMinutes = viewModel.sessionDuration.value
    val skipBreak = viewModel.skipBreak.value
    val goalTitle = viewModel.goalTitle.value

    var minutesDraft by remember { mutableStateOf(timerMinutes.toString()) }

    // Keep text draft synced whenever timerValue changes via stepper or presets
    LaunchedEffect(timerMinutes) {
        if (minutesDraft.toIntOrNull() != timerMinutes) {
            minutesDraft = timerMinutes.toString()
        }
        viewModel.updateSessionsAndBreaks()
        viewModel.sessionDurationCalculation()
        Log.d(
            "SessionSettings",
            "timerValue=$timerMinutes sessions=${viewModel.numSessions.intValue} breaks=${viewModel.numBreaks.intValue} sessionDuration=${viewModel.sessionDuration.value}"
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Focus Setup",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        )
                        if (goalTitle.isNotBlank()) {
                            Text(
                                text = goalTitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SetupGoldSoft.copy(alpha = 0.8f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    actionIconContentColor = colorScheme.onSurface,
                    titleContentColor = colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back_icon),
                            contentDescription = "Back",
                            tint = colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorScheme.background,
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SetupGold,
                            contentColor = SetupInk
                        ),
                        onClick = {
                            val parsed = minutesDraft.toIntOrNull()
                            if (parsed != null) {
                                viewModel.setTimerMinutes(parsed)
                            }
                            viewModel.updateSessionsAndBreaks()
                            viewModel.sessionDurationCalculation()
                            Log.d(
                                "SessionSettings",
                                "NAV start: timerValue=${viewModel.timerValue.value} sessions=${viewModel.numSessions.intValue} breaks=${viewModel.numBreaks.intValue} sessionDuration=${viewModel.sessionDuration.value}"
                            )
                            nav.navigate(
                                "$SESSION_SCREEN?goalId=${viewModel.goalId.value}" +
                                    "&totalSessions=${viewModel.numSessions.intValue}" +
                                    "&sessionDuration=${viewModel.sessionDuration.value}" +
                                    "&progressDate=${viewModel.progressDate.value}"
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Start Focus Session",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero duration stepper card
            val heroGradient = Brush.verticalGradient(
                colors = listOf(Color(0xFF2B2616), Color(0xFF1D1A10))
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, SetupGold.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .background(heroGradient)
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "TOTAL FOCUS TIME",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SetupGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepperCircleButton(
                            icon = Icons.Rounded.Remove,
                            contentDescription = "Decrease duration",
                            enabled = timerMinutes > 10,
                            highlighted = false,
                            onClick = { viewModel.decreaseTimer() }
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BasicTextField(
                                value = minutesDraft,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(3)
                                    minutesDraft = digits
                                    val parsed = digits.toIntOrNull()
                                    if (parsed != null && parsed in 10..240) {
                                        viewModel.setTimerMinutes(parsed)
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                cursorBrush = SolidColor(SetupGold),
                                textStyle = TextStyle(
                                    textAlign = TextAlign.Center,
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.width(124.dp)
                            )
                            Text(
                                text = formatReadableDuration(timerMinutes),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SetupGoldSoft.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        StepperCircleButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Increase duration",
                            enabled = timerMinutes < 240,
                            highlighted = true,
                            onClick = { viewModel.increaseTimer() }
                        )
                    }

                    // Quick duration presets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SessionPresets.forEach { preset ->
                            val selected = timerMinutes == preset
                            val label = if (preset >= 60 && preset % 60 == 0) {
                                "${preset / 60}h"
                            } else {
                                "${preset}m"
                            }
                            Surface(
                                onClick = { viewModel.setTimerMinutes(preset) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) SetupGold else SetupSubtle,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SetupGold else colorScheme.onSurface.copy(alpha = 0.12f)
                                )
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) SetupInk else colorScheme.onSurface.copy(alpha = 0.82f)
                                    ),
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Session breakdown card
            val effectiveBreaks = if (skipBreak) 0 else numBreaks
            val summaryText = when (effectiveBreaks) {
                0 -> "Continuous focus — no breaks"
                1 -> "$numSessions focus blocks with 1 short break"
                else -> "$numSessions focus blocks with $effectiveBreaks short breaks"
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SetupCard,
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Session Breakdown",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        )
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BreakdownStatTile(
                            modifier = Modifier.weight(1f),
                            label = "BLOCKS",
                            value = "${numSessions}×",
                            accent = SetupGold
                        )
                        BreakdownStatTile(
                            modifier = Modifier.weight(1f),
                            label = "EACH BLOCK",
                            value = "${blockMinutes}m",
                            accent = SetupGoldSoft
                        )
                        BreakdownStatTile(
                            modifier = Modifier.weight(1f),
                            label = "BREAKS",
                            value = if (effectiveBreaks == 0) "None" else "${effectiveBreaks}× 5m",
                            accent = if (effectiveBreaks > 0) SetupGreen else colorScheme.onSurface.copy(alpha = 0.55f)
                        )
                    }

                    // Visual rhythm preview strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(numSessions) { idx ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SetupGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, SetupGold.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Timer,
                                        contentDescription = null,
                                        tint = SetupGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${blockMinutes}m",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = SetupGoldSoft
                                        )
                                    )
                                }
                            }
                            if (idx < effectiveBreaks) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SetupGreen.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, SetupGreen.copy(alpha = 0.32f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Coffee,
                                            contentDescription = null,
                                            tint = SetupGreen,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "5m",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = SetupGreen
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colorScheme.onSurface.copy(alpha = 0.08f))

                    // Skip break switch
                    val skipEnabled = timerMinutes >= 30
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Skip breaks",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (skipEnabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.45f)
                                )
                            )
                            Text(
                                text = if (skipEnabled) {
                                    "Focus straight through without 5-min pauses"
                                } else {
                                    "Available for sessions 30 min or longer"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorScheme.onSurface.copy(alpha = if (skipEnabled) 0.65f else 0.4f)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Switch(
                            checked = skipBreak,
                            onCheckedChange = { viewModel.toggleSkipBreak() },
                            enabled = skipEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SetupInk,
                                checkedTrackColor = SetupGold,
                                uncheckedThumbColor = colorScheme.onSurface.copy(alpha = 0.7f),
                                uncheckedTrackColor = SetupSubtle,
                                uncheckedBorderColor = colorScheme.onSurface.copy(alpha = 0.2f),
                                disabledUncheckedTrackColor = SetupSubtle.copy(alpha = 0.6f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = when {
            !enabled -> SetupSubtle.copy(alpha = 0.5f)
            highlighted -> SetupGold
            else -> SetupSubtle
        },
        border = BorderStroke(
            1.dp,
            when {
                !enabled -> colorScheme.onSurface.copy(alpha = 0.08f)
                highlighted -> SetupGold
                else -> SetupGold.copy(alpha = 0.35f)
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> colorScheme.onSurface.copy(alpha = 0.3f)
                    highlighted -> SetupInk
                    else -> SetupGold
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BreakdownStatTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SetupSubtle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.7.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface.copy(alpha = 0.52f)
                ),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = accent
                ),
                maxLines = 1
            )
        }
    }
}

private fun formatReadableDuration(minutes: Int): String {
    return when {
        minutes >= 60 && minutes % 60 == 0 -> "${minutes / 60} ${if (minutes == 60) "hour" else "hours"} ($minutes mins)"
        minutes > 60 -> "${minutes / 60}h ${minutes % 60}m ($minutes mins)"
        else -> "minutes"
    }
}
