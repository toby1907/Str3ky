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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.toby1907.str3ky.ui.add_challenge_screen.AddScreenViewModel

val colorPalette = listOf(
    listOf(
        Color(0xFFD9C76F),
        Color(0xFFF59E0B),
        Color(0xFFEF4444),
        Color(0xFFEC4899)
    ),
    listOf(
        Color(0xFFA855F7),
        Color(0xFF6366F1),
        Color(0xFF3B82F6),
        Color(0xFF06B6D4)
    ),
    listOf(
        Color(0xFF14B8A6),
        Color(0xFF10B981),
        Color(0xFF84CC16),
        Color(0xFFEAB308)
    ),
    listOf(
        Color(0xFFFF888A),
        Color(0xFFCF94DA),
        Color(0xFF81DEEA),
        Color(0xFFFDE68A)
    ),
    listOf(
        Color(0xFF94A3B8),
        Color(0xFF64748B),
        Color(0xFF8B5CF6),
        Color(0xFFF97316)
    )
)

@Composable
fun ColorsDialog(
    viewModel: AddScreenViewModel,
    onColorClicked: (Int) -> Unit,
    onCancel: () -> Unit,
    onOk: () -> Unit
) {
    val selectedColorArgb = viewModel.goalColor.value

    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF211F16),
            border = BorderStroke(1.dp, Color(0xFFD9C76F).copy(alpha = 0.28f)),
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
                        text = "Challenge Color",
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

                ColorGrid(
                    colorPalette = colorPalette,
                    selectedColorArgb = selectedColorArgb,
                    onClick = onColorClicked,
                    onOk = onOk
                )
            }
        }
    }
}

@Composable
fun ColorGrid(
    colorPalette: List<List<Color>>,
    selectedColorArgb: Int? = null,
    onClick: (Int) -> Unit,
    onOk: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        colorPalette.forEach { colorRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                colorRow.forEach { color ->
                    val isSelected = selectedColorArgb == color.toArgb()
                    val checkTint = if (color.luminance() > 0.55f) Color(0xFF15130B) else Color.White
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(color, CircleShape)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.16f),
                                shape = CircleShape
                            )
                            .clickable {
                                onClick(color.toArgb())
                                onOk()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = checkTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
