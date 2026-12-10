package com.toby1907.str3ky.ui.main.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.toby1907.str3ky.use_case.util.GoalOrder
import com.toby1907.str3ky.use_case.util.OrderType

private val SortGold = Color(0xFFD9C76F)
private val SortInk = Color(0xFF15130B)
private val SortCard = Color(0xFF211F16)
private val SortChipBg = Color(0xFF17150E)

@Composable
fun OrderSection(
    modifier: Modifier = Modifier,
    noteOrder: GoalOrder = GoalOrder.Date(OrderType.Descending),
    onOrderChange: (GoalOrder) -> Unit
) {
    val isAscending = noteOrder.orderType is OrderType.Ascending

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SortCard,
        border = BorderStroke(1.dp, SortGold.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SortChip(
                    label = "Date",
                    selected = noteOrder is GoalOrder.Date,
                    onClick = { onOrderChange(GoalOrder.Date(noteOrder.orderType)) }
                )
                SortChip(
                    label = "Title",
                    selected = noteOrder is GoalOrder.Title,
                    onClick = { onOrderChange(GoalOrder.Title(noteOrder.orderType)) }
                )
                SortChip(
                    label = "Color",
                    selected = noteOrder is GoalOrder.Color,
                    onClick = { onOrderChange(GoalOrder.Color(noteOrder.orderType)) }
                )
            }

            Surface(
                onClick = {
                    val toggled = if (isAscending) OrderType.Descending else OrderType.Ascending
                    onOrderChange(noteOrder.copy(toggled))
                },
                shape = RoundedCornerShape(50),
                color = SortGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SortGold.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                        contentDescription = if (isAscending) "Ascending" else "Descending",
                        tint = SortGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isAscending) "Asc" else "Desc",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SortGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SortChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) SortGold else SortChipBg,
        border = BorderStroke(
            1.dp,
            if (selected) SortGold else colorScheme.onSurface.copy(alpha = 0.12f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SortInk else colorScheme.onSurface.copy(alpha = 0.8f)
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
