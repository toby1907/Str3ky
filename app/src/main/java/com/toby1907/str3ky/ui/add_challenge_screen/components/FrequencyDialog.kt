package com.toby1907.str3ky.ui.add_challenge_screen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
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
import androidx.compose.ui.window.Dialog
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import com.toby1907.str3ky.ui.add_challenge_screen.AddChallengeEvent
import com.toby1907.str3ky.ui.add_challenge_screen.AddScreenViewModel

private val FreqGold = Color(0xFFD9C76F)
private val FreqInk = Color(0xFF15130B)
private val FreqCardBg = Color(0xFF211F16)
private val FreqSubtle = Color(0xFF17150E)

@Composable
fun FrequencyDialog(
    viewModel: AddScreenViewModel,
    onCancel: () -> Unit,
    onOk: () -> Unit
) {
    var isCustom by remember {
        mutableStateOf(viewModel.frequency.value.frequency.dayOption == Occurrence.CUSTOM)
    }

    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = FreqCardBg,
            border = BorderStroke(1.dp, FreqGold.copy(alpha = 0.28f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Challenge Schedule",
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

                // Segmented mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScheduleModeChip(
                        label = "Every day",
                        selected = !isCustom,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            isCustom = false
                            viewModel.onEvent(
                                AddChallengeEvent.Frequency(
                                    OccurrenceSelection(Occurrence.DAILY, emptySet())
                                )
                            )
                        }
                    )
                    ScheduleModeChip(
                        label = "Specific days",
                        selected = isCustom,
                        modifier = Modifier.weight(1f),
                        onClick = { isCustom = true }
                    )
                }

                if (isCustom) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Choose active days of the week",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        )
                        DayOfWeekSelectionScreen(viewModel = viewModel)
                    }
                }

                Button(
                    onClick = onOk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FreqGold,
                        contentColor = FreqInk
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

@Composable
private fun ScheduleModeChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) FreqGold else FreqSubtle,
        border = BorderStroke(
            1.dp,
            if (selected) FreqGold else colorScheme.onSurface.copy(alpha = 0.14f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) FreqInk else colorScheme.onSurface.copy(alpha = 0.85f)
                )
            )
        }
    }
}

@Composable
fun DayOfWeekSelectionScreen(viewModel: AddScreenViewModel) {
    val daysOfWeek = listOf(
        "Mon" to "M",
        "Tue" to "T",
        "Wed" to "W",
        "Thu" to "T",
        "Fri" to "F",
        "Sat" to "S",
        "Sun" to "S"
    )
    val selectedDays = viewModel.selectedDays.value

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        daysOfWeek.forEach { (abbr, shortLabel) ->
            val isSelected = selectedDays.contains(abbr)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) FreqGold else FreqSubtle)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) FreqGold else colorScheme.onSurface.copy(alpha = 0.18f),
                        shape = CircleShape
                    )
                    .clickable {
                        if (isSelected) {
                            if (selectedDays.size > 1) {
                                viewModel.removeDay(abbr)
                            }
                        } else {
                            viewModel.addDay(abbr)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = shortLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) FreqInk else colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                )
            }
        }
    }
}
