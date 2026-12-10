package com.toby1907.str3ky.ui.add_challenge_screen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val PickerGold = Color(0xFFD9C76F)
private val PickerGoldSoft = Color(0xFFF3E49D)
private val PickerInk = Color(0xFF15130B)
private val PickerCardBg = Color(0xFF211F16)
private val PickerSubtle = Color(0xFF17150E)
private val PickerText = Color(0xFFEAE3CF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hourOfDay: Int, minute: Int) -> Unit,
    onClear: (() -> Unit)? = null
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    var useKeyboardInput by remember { mutableStateOf(false) }

    val pickerColors = TimePickerDefaults.colors(
        clockDialColor = PickerSubtle,
        clockDialSelectedContentColor = PickerInk,
        clockDialUnselectedContentColor = PickerText,
        selectorColor = PickerGold,
        containerColor = PickerCardBg,
        periodSelectorBorderColor = PickerGold.copy(alpha = 0.35f),
        periodSelectorSelectedContainerColor = PickerGold,
        periodSelectorUnselectedContainerColor = PickerSubtle,
        periodSelectorSelectedContentColor = PickerInk,
        periodSelectorUnselectedContentColor = PickerText.copy(alpha = 0.78f),
        timeSelectorSelectedContainerColor = PickerGold.copy(alpha = 0.22f),
        timeSelectorUnselectedContainerColor = PickerSubtle,
        timeSelectorSelectedContentColor = PickerGoldSoft,
        timeSelectorUnselectedContentColor = PickerText
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 360.dp),
            shape = RoundedCornerShape(24.dp),
            color = PickerCardBg,
            border = BorderStroke(1.dp, PickerGold.copy(alpha = 0.28f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily Reminder",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { useKeyboardInput = !useKeyboardInput },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (useKeyboardInput) {
                                    Icons.Outlined.Schedule
                                } else {
                                    Icons.Outlined.Keyboard
                                },
                                contentDescription = if (useKeyboardInput) {
                                    "Switch to clock dial"
                                } else {
                                    "Switch to keyboard input"
                                },
                                tint = PickerGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = colorScheme.onSurface.copy(alpha = 0.75f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (useKeyboardInput) {
                        TimeInput(
                            state = timePickerState,
                            colors = pickerColors
                        )
                    } else {
                        TimePicker(
                            state = timePickerState,
                            colors = pickerColors
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (onClear != null) {
                        TextButton(onClick = onClear) {
                            Text(
                                text = "Turn off",
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = "Cancel",
                                color = colorScheme.onSurface.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onConfirm(timePickerState.hour, timePickerState.minute)
                        },
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PickerGold,
                            contentColor = PickerInk
                        )
                    ) {
                        Text(
                            text = "Set Time",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
