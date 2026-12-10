package com.toby1907.str3ky.ui.add_challenge_screen

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.millisecondsToMinutes
import com.toby1907.str3ky.ui.add_challenge_screen.components.ColorsDialog
import com.toby1907.str3ky.ui.add_challenge_screen.components.FocusDurationDialog
import com.toby1907.str3ky.ui.add_challenge_screen.components.FrequencyDialog
import com.toby1907.str3ky.ui.add_challenge_screen.components.ReminderTimePickerDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SheetBg = Color(0xFF1B1911)
private val SheetCard = Color(0xFF242117)
private val SheetFieldBg = Color(0xFF16140D)
private val SheetGold = Color(0xFFD9C76F)
private val SheetInk = Color(0xFF15130B)

private val QuickSwatches = listOf(
    Color(0xFFD9C76F),
    Color(0xFFF59E0B),
    Color(0xFFEF4444),
    Color(0xFFA855F7),
    Color(0xFF3B82F6),
    Color(0xFF10B981)
)

private val QuickFocusPresets = listOf(15, 25, 30, 45, 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InlineAddChallengeSheet(
    viewModel: AddScreenViewModel,
    onDismissRequest: () -> Unit,
) {
    var showColorDialog by remember { mutableStateOf(false) }
    var showFrequencyDialog by remember { mutableStateOf(false) }
    var showFocusDurationDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alarmPermissionNeeded by viewModel.alarmPermissionNeeded.collectAsState(initial = null)
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val requestClose = {
        if (viewModel.hasUnsavedDraft()) {
            showDiscardDialog = true
        } else {
            onDismissRequest()
        }
    }

    LaunchedEffect(alarmPermissionNeeded) {
        alarmPermissionNeeded?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                } catch (_: Exception) {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                }
            }
        }
    }

    val isEditing = viewModel.isEditing.value
    val title = viewModel.goalName.value.goalName
    val description = viewModel.description.value.description
    val selectedColor = Color(viewModel.goalColor.value)
    val focusMinutes = millisecondsToMinutes(viewModel.focusTime.value.focusTime)
    val noOfDays = viewModel.noOfDays.value.noOfDays
    val alarmTime = viewModel.alarmTime.value.alarmTime

    val frequencyLabel = when {
        viewModel.frequency.value.frequency.dayOption == Occurrence.DAILY -> "Every day"
        viewModel.selectedDays.value.isEmpty() || viewModel.selectedDays.value.size == 7 -> "Every day"
        viewModel.selectedDays.value.size <= 3 -> viewModel.selectedDays.value.joinToString(", ")
        else -> "${viewModel.selectedDays.value.size} days / week"
    }
    val reminderLabel = alarmTime?.let { formatter.format(Date(it)) } ?: "Off"
    val focusBadgeLabel = when {
        focusMinutes == 0 -> "Optional"
        focusMinutes >= 60 && focusMinutes % 60 == 0 -> "${focusMinutes / 60}h"
        focusMinutes > 60 -> "${focusMinutes / 60}h ${focusMinutes % 60}m"
        else -> "$focusMinutes mins"
    }

    ModalBottomSheet(
        onDismissRequest = requestClose,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = SheetBg,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colorScheme.onSurface.copy(alpha = 0.22f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(selectedColor.copy(alpha = 0.22f))
                            .border(1.5.dp, selectedColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = selectedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isEditing) "Edit Challenge" else "New Challenge",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (isEditing) "Update your daily focus plan" else "Set your goal and daily rhythm",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.62f)
                            )
                        )
                    }
                }

                IconButton(
                    onClick = requestClose,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Scrollable form body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Title & optional notes
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = title,
                        onValueChange = { viewModel.onEvent(AddChallengeEvent.EnteredName(it)) },
                        label = { Text("Challenge title") },
                        placeholder = {
                            Text(
                                text = "e.g., Read 30 pages, Deep work...",
                                color = colorScheme.onSurface.copy(alpha = 0.42f)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SheetGold,
                            unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.16f),
                            focusedLabelColor = SheetGold,
                            unfocusedLabelColor = colorScheme.onSurface.copy(alpha = 0.65f),
                            focusedContainerColor = SheetFieldBg,
                            unfocusedContainerColor = SheetFieldBg,
                            cursorColor = SheetGold,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface
                        )
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = description,
                        onValueChange = { viewModel.onEvent(AddChallengeEvent.EnteredDescription(it)) },
                        label = { Text("Notes (optional)") },
                        placeholder = {
                            Text(
                                text = "Why this challenge matters to you...",
                                color = colorScheme.onSurface.copy(alpha = 0.42f)
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SheetGold,
                            unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.14f),
                            focusedLabelColor = SheetGold,
                            unfocusedLabelColor = colorScheme.onSurface.copy(alpha = 0.6f),
                            focusedContainerColor = SheetFieldBg,
                            unfocusedContainerColor = SheetFieldBg,
                            cursorColor = SheetGold,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface
                        )
                    )
                }

                // Inline Color Accent Picker
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SheetSectionLabel(text = "ACCENT COLOR")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickSwatches.forEach { swatch ->
                            val isSelected = viewModel.goalColor.value == swatch.toArgb()
                            val checkTint = if (swatch.luminance() > 0.55f) SheetInk else Color.White
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.16f),
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.onColorSelected(swatch.toArgb()) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected color",
                                        tint = checkTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // "More colors" button
                        val isCustomColor = QuickSwatches.none { it.toArgb() == viewModel.goalColor.value }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isCustomColor) selectedColor else SheetCard)
                                .border(
                                    width = if (isCustomColor) 2.5.dp else 1.dp,
                                    color = if (isCustomColor) Color.White else colorScheme.onSurface.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                                .clickable { showColorDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "More colors",
                                tint = if (isCustomColor && selectedColor.luminance() > 0.55f) SheetInk else colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Inline Daily Focus Goal Quick-Picks
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SheetSectionLabel(text = "DAILY FOCUS GOAL")
                        Text(
                            text = focusBadgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SheetGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickFocusPresets.forEach { mins ->
                            val selected = focusMinutes == mins
                            SheetPillChip(
                                label = "${mins}m",
                                selected = selected,
                                onClick = {
                                    viewModel.setFocusDurationMinutes(if (selected) 0 else mins)
                                }
                            )
                        }
                        val isCustomFocus = focusMinutes > 0 && focusMinutes !in QuickFocusPresets
                        SheetPillChip(
                            label = if (isCustomFocus) focusBadgeLabel else "Custom",
                            selected = isCustomFocus,
                            onClick = { showFocusDurationDialog = true }
                        )
                    }
                }

                // Inline Challenge Length (Streak Goal)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SheetSectionLabel(text = "CHALLENGE LENGTH")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Goal.no_of_days.forEach { days ->
                            val selected = noOfDays == days
                            Surface(
                                onClick = { viewModel.onNoOfDaysSelected(days) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) SheetGold else SheetCard,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SheetGold else colorScheme.onSurface.copy(alpha = 0.12f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${days}d",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) SheetInk else colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Grouped Schedule & Reminder Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SheetCard,
                    border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SheetOptionRow(
                            icon = Icons.Outlined.CalendarMonth,
                            title = "Schedule",
                            value = frequencyLabel,
                            onClick = { showFrequencyDialog = true }
                        )

                        HorizontalDivider(color = colorScheme.onSurface.copy(alpha = 0.08f))

                        SheetOptionRow(
                            icon = Icons.Outlined.Alarm,
                            title = "Daily Reminder",
                            value = reminderLabel,
                            valueHighlight = alarmTime != null,
                            trailingAction = if (alarmTime != null) {
                                {
                                    IconButton(
                                        onClick = { viewModel.clearAlarmTime() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear reminder",
                                            tint = colorScheme.onSurface.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else null,
                            onClick = { showTimePickerDialog = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Sticky high-contrast primary CTA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SheetBg
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colorScheme.onSurface.copy(alpha = 0.08f))
                    Button(
                        onClick = { viewModel.onEvent(AddChallengeEvent.SaveNote) },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SheetGold,
                            contentColor = SheetInk,
                            disabledContainerColor = SheetGold.copy(alpha = 0.25f),
                            disabledContentColor = colorScheme.onSurface.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = if (isEditing) "Save Changes" else "Create Challenge",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = SheetCard,
            title = {
                Text(
                    text = "Discard challenge?",
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your unsaved changes will be lost.",
                    color = colorScheme.onSurface.copy(alpha = 0.78f)
                )
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Keep editing", color = colorScheme.onSurface.copy(alpha = 0.8f))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    viewModel.resetDraft()
                    onDismissRequest()
                }) {
                    Text("Discard", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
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
    if (showTimePickerDialog) {
        val initialCal = remember(alarmTime) {
            Calendar.getInstance().apply {
                if (alarmTime != null) timeInMillis = alarmTime
            }
        }
        ReminderTimePickerDialog(
            initialHour = initialCal[Calendar.HOUR_OF_DAY],
            initialMinute = initialCal[Calendar.MINUTE],
            onDismiss = { showTimePickerDialog = false },
            onConfirm = { hourOfDay, minute ->
                val selectedTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                viewModel.onEvent(AddChallengeEvent.AlarmTime(selectedTime))
                showTimePickerDialog = false
            },
            onClear = if (alarmTime != null) {
                {
                    viewModel.clearAlarmTime()
                    showTimePickerDialog = false
                }
            } else null
        )
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            color = colorScheme.onSurface.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
    )
}

@Composable
private fun SheetPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) SheetGold else SheetCard,
        border = BorderStroke(
            1.dp,
            if (selected) SheetGold else colorScheme.onSurface.copy(alpha = 0.12f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SheetInk else colorScheme.onSurface.copy(alpha = 0.85f)
            ),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun SheetOptionRow(
    icon: ImageVector,
    title: String,
    value: String,
    valueHighlight: Boolean = false,
    trailingAction: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SheetGold,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (valueHighlight) SheetGold else colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = if (valueHighlight) FontWeight.SemiBold else FontWeight.Normal
            )
        )
        if (trailingAction != null) {
            trailingAction()
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colorScheme.onSurface.copy(alpha = 0.45f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
