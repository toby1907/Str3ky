package com.toby1907.str3ky.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val SpotlightGold = Color(0xFFD9C76F)
private val SpotlightCardBg = Color(0xFF211F16)
private val SpotlightInk = Color(0xFF15130B)

enum class HomeTourTarget {
    ADD_FAB,
    ACHIEVEMENTS,
    MORE_MENU
}

data class HomeTourStep(
    val target: HomeTourTarget,
    val title: String,
    val description: String
)

val defaultHomeTourSteps = listOf(
    HomeTourStep(
        target = HomeTourTarget.ADD_FAB,
        title = "Create a Challenge",
        description = "Tap + anytime to add a challenge, choose your daily focus time, and set optional reminders."
    ),
    HomeTourStep(
        target = HomeTourTarget.ACHIEVEMENTS,
        title = "Your Trophy Cabinet",
        description = "Track your total focus hours, longest and current streaks, and claim badges as you unlock them."
    ),
    HomeTourStep(
        target = HomeTourTarget.MORE_MENU,
        title = "Settings & Tour Replay",
        description = "Manage notifications, exact reminders, and replay this walkthrough anytime from Settings."
    )
)

@Composable
fun HomeSpotlightTour(
    targetBounds: Map<HomeTourTarget, Rect>,
    steps: List<HomeTourStep> = defaultHomeTourSteps,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (steps.isEmpty()) return

    var stepIndex by remember { mutableIntStateOf(0) }
    val currentStep = steps[stepIndex.coerceIn(0, steps.lastIndex)]
    val activeRect = targetBounds[currentStep.target]
    val density = LocalDensity.current
    val paddingPx = with(density) { 10.dp.toPx() }
    val cornerPx = with(density) { 16.dp.toPx() }
    val strokePx = with(density) { 2.5.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(stepIndex) {
                detectTapGestures {
                    if (stepIndex < steps.lastIndex) {
                        stepIndex++
                    } else {
                        onFinish()
                    }
                }
            }
    ) {
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val isTargetInUpperHalf = (activeRect?.center?.y ?: (screenHeightPx * 0.5f)) < screenHeightPx * 0.5f

        // Dark scrim with transparent rounded spotlight cutout + glowing gold border
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.78f))

            if (activeRect != null) {
                val left = (activeRect.left - paddingPx).coerceAtLeast(0f)
                val top = (activeRect.top - paddingPx).coerceAtLeast(0f)
                val width = (activeRect.width + paddingPx * 2f).coerceAtMost(size.width - left)
                val height = (activeRect.height + paddingPx * 2f).coerceAtMost(size.height - top)

                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = SpotlightGold,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = strokePx)
                )
            }
        }

        // Coach-mark tooltip card placed safely opposite the highlighted target
        val cardModifier = if (activeRect != null) {
            if (isTargetInUpperHalf) {
                val topOffsetPx = (activeRect.bottom + paddingPx + with(density) { 16.dp.toPx() })
                    .roundToInt()
                    .coerceIn(0, (screenHeightPx * 0.65f).roundToInt())
                Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, topOffsetPx) }
            } else {
                val bottomDistancePx = (screenHeightPx - activeRect.top + paddingPx + with(density) { 16.dp.toPx() })
                    .roundToInt()
                    .coerceIn(0, (screenHeightPx * 0.65f).roundToInt())
                Modifier
                    .align(Alignment.BottomCenter)
                    .offset { IntOffset(0, -bottomDistancePx) }
            }
        } else {
            Modifier.align(Alignment.Center)
        }

        Surface(
            modifier = cardModifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = SpotlightCardBg,
            border = BorderStroke(1.2.dp, SpotlightGold.copy(alpha = 0.55f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "STEP ${stepIndex + 1} OF ${steps.size}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SpotlightGold,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = currentStep.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                )
                Text(
                    text = currentStep.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish) {
                        Text(
                            text = "Skip tour",
                            color = colorScheme.onSurface.copy(alpha = 0.68f)
                        )
                    }

                    Button(
                        onClick = {
                            if (stepIndex < steps.lastIndex) {
                                stepIndex++
                            } else {
                                onFinish()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpotlightGold,
                            contentColor = SpotlightInk
                        )
                    ) {
                        Text(
                            text = if (stepIndex == steps.lastIndex) "Got it!" else "Next",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
