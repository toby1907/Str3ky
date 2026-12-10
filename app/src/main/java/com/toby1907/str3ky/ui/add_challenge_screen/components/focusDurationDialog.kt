package com.toby1907.str3ky.ui.add_challenge_screen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.toby1907.str3ky.millisecondsToMinutes
import com.toby1907.str3ky.ui.add_challenge_screen.AddScreenViewModel

private val FocusGold = Color(0xFFD9C76F)
private val FocusInk = Color(0xFF15130B)
private val FocusCardBg = Color(0xFF211F16)
private val FocusSubtle = Color(0xFF17150E)

@Composable
fun FocusDurationDialog(
    viewModel: AddScreenViewModel,
    onCancel: () -> Unit,
    onOk: () -> Unit
) {
    val currentMinutes = millisecondsToMinutes(viewModel.focusTime.value.focusTime)
    val presets = listOf(15, 25, 30, 45, 60, 90, 120)

    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = FocusCardBg,
            border = BorderStroke(1.dp, FocusGold.copy(alpha = 0.28f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily Focus Goal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = colorScheme.onSurface.copy(alpha = 0.75f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Large centered stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentMinutes >= 10) {
                                viewModel.timerDecrement()
                            } else {
                                viewModel.setFocusDurationMinutes(0)
                            }
                        },
                        enabled = currentMinutes > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FocusSubtle)
                            .border(1.dp, FocusGold.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease focus duration",
                            tint = FocusGold
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatMinutesReadable(currentMinutes),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                fontSize = 30.sp
                            )
                        )
                        Text(
                            text = if (currentMinutes == 0) "No daily target" else "per active day",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = FocusGold.copy(alpha = 0.85f)
                            )
                        )
                    }

                    IconButton(
                        onClick = {
                            if (currentMinutes < 240) {
                                viewModel.timerIncrement()
                            }
                        },
                        enabled = currentMinutes < 240,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FocusGold)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase focus duration",
                            tint = FocusInk
                        )
                    }
                }

                // Quick presets in 2 tidy rows
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.chunked(4).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { mins ->
                                val selected = currentMinutes == mins
                                Surface(
                                    onClick = { viewModel.setFocusDurationMinutes(mins) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) FocusGold else FocusSubtle,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) FocusGold else colorScheme.onSurface.copy(alpha = 0.12f)
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${mins}m",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) FocusInk else colorScheme.onSurface.copy(alpha = 0.85f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onOk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FocusGold,
                        contentColor = FocusInk
                    )
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

private fun formatMinutesReadable(minutes: Int): String {
    val hours = minutes / 60
    val rem = minutes % 60
    return when {
        minutes == 0 -> "0m"
        hours > 0 && rem > 0 -> "${hours}h ${rem}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}
