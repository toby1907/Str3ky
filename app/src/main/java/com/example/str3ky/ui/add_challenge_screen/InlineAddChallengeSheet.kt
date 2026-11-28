package com.example.str3ky.ui.add_challenge_screen

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults.assistChipColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.str3ky.data.Occurrence
import com.example.str3ky.millisecondsToMinutes
import com.example.str3ky.ui.add_challenge_screen.components.ColorsDialog
import com.example.str3ky.ui.add_challenge_screen.components.FocusDurationDialog
import com.example.str3ky.ui.add_challenge_screen.components.FrequencyDialog
import com.example.str3ky.ui.add_challenge_screen.components.NoOfDaysDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InlineAddChallengeSheet(
    viewModel: AddScreenViewModel,
    onDismissRequest: () -> Unit,
) {
    var showColorDialog by remember { mutableStateOf(false) }
    var showFrequencyDialog by remember { mutableStateOf(false) }
    var showFocusDurationDialog by remember { mutableStateOf(false) }
    var showNoOfDaysDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val alarmPermissionNeeded by viewModel.alarmPermissionNeeded.collectAsState(initial = null)
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(alarmPermissionNeeded) {
        alarmPermissionNeeded?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            android.net.Uri.parse("package:${context.packageName}")
                        )
                    )
                } catch (_: Exception) {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                }
            }
        }
    }

    val frequencyLabel = when {
        viewModel.frequency.value.frequency.dayOption == Occurrence.DAILY -> "Daily"
        viewModel.frequency.value.frequency.selectedDays.isEmpty() -> "Daily"
        else -> "${viewModel.frequency.value.frequency.selectedDays.size} days weekly"
    }
    val reminderLabel = viewModel.alarmTime.value.alarmTime?.let { formatter.format(Date(it)) } ?: "Not set"
    val focusLabel = "${millisecondsToMinutes(viewModel.focusTime.value.focusTime)} mins"
    val noOfDaysLabel = "${viewModel.noOfDays.value.noOfDays} days"

    ModalBottomSheet(
        onDismissRequest = {
            if (viewModel.hasUnsavedDraft()) {
                showDiscardDialog = true
            } else {
                onDismissRequest()
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.goalName.value.goalName,
                onValueChange = { viewModel.onEvent(AddChallengeEvent.EnteredName(it)) },
                label = { Text("New challenge") },
                singleLine = true
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = viewModel.description.value.description,
                onValueChange = { viewModel.onEvent(AddChallengeEvent.EnteredDescription(it)) },
                label = { Text("Add details") },
                minLines = 3,
                maxLines = 4
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { showColorDialog = true },
                    label = { Text("Color") },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(Color(viewModel.goalColor.value), CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    },
                    colors = assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
                AssistChip(
                    onClick = { showFrequencyDialog = true },
                    label = { Text("Frequency: $frequencyLabel") },
                    colors = assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
                AssistChip(
                    onClick = {
                        val now = Calendar.getInstance()
                        TimePickerDialog(
                            context,
                            { _, hourOfDay: Int, minute: Int ->
                                val selectedTime = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                                    set(Calendar.MINUTE, minute)
                                }.timeInMillis
                                viewModel.onEvent(AddChallengeEvent.AlarmTime(selectedTime))
                            },
                            now[Calendar.HOUR_OF_DAY],
                            now[Calendar.MINUTE],
                            false
                        ).show()
                    },
                    label = { Text("Reminder: $reminderLabel") },
                    colors = assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
                AssistChip(
                    onClick = { showFocusDurationDialog = true },
                    label = { Text("Focus: $focusLabel") },
                    colors = assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
                AssistChip(
                    onClick = { showNoOfDaysDialog = true },
                    label = { Text("No. of days: $noOfDaysLabel") },
                    colors = assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { viewModel.onEvent(AddChallengeEvent.SaveNote) },
                    enabled = viewModel.goalName.value.goalName.isNotBlank()
                ) {
                    Text("Save")
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard current challenge?") },
            text = { Text("Are you sure you want to discard this draft?") },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    viewModel.resetDraft()
                    onDismissRequest()
                }) {
                    Text("Discard")
                }
            }
        )
    }

    if (showColorDialog) {
        ColorsDialog(
            viewModel = viewModel,
            onColorClicked = viewModel::onColorSelected,
            onCancel = { showColorDialog = false },
            onOk = { showColorDialog = false }
        )
    }
    if (showFrequencyDialog) {
        FrequencyDialog(
            viewModel = viewModel,
            onCancel = { showFrequencyDialog = false },
            onOk = { showFrequencyDialog = false }
        )
    }
    if (showFocusDurationDialog) {
        FocusDurationDialog(
            viewModel = viewModel,
            onCancel = { showFocusDurationDialog = false },
            onOk = { showFocusDurationDialog = false }
        )
    }
    if (showNoOfDaysDialog) {
        NoOfDaysDialog(
            viewModel = viewModel,
            onCancel = { showNoOfDaysDialog = false },
            onOk = { showNoOfDaysDialog = false }
        )
    }
}
