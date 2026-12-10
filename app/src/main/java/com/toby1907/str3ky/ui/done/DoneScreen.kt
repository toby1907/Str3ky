package com.toby1907.str3ky.ui.done

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.toby1907.str3ky.R
import com.toby1907.str3ky.millisecondsToMinutes
import com.toby1907.str3ky.toMinutes
import com.toby1907.str3ky.ui.nav.ACHIEVEMENTS_SCREEN
import com.toby1907.str3ky.ui.nav.MAIN_SCREEN
import com.toby1907.str3ky.ui.nav.PROGRESS_SCREEN
import kotlinx.coroutines.delay

private val DoneGold = Color(0xFFD9C76F)
private val DoneGoldSoft = Color(0xFFF3E49D)
private val DoneInk = Color(0xFF15130B)
private val DoneCard = Color(0xFF211F16)
private val DoneBannerBg = Color(0xFF282313)
private val DoneGreen = Color(0xFF6EE7B7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletedScreen(
    viewModel: DoneScreenViewModel = hiltViewModel(),
    sessionDuration: Long,
    nav: NavHostController
) {
    val unlocked by viewModel.unlockedAchievements.collectAsState()
    val currentGoalId by viewModel.currentGoalId.collectAsState()
    val currentProgressDate by viewModel.progressDate.collectAsState()
    val dayHourSpent by viewModel.dayHourSpent.collectAsState()
    val streakValue by viewModel.completedStreak.collectAsState()
    var showBanner by remember { mutableStateOf(unlocked.isNotEmpty()) }

    val goal = viewModel.goal.value.goal
    val dailyTargetMinutes = goal?.focusSet?.toMinutes() ?: 0L
    val dayMinutesSpent = dayHourSpent.toMinutes()
    val remainingMinutes = (dailyTargetMinutes - dayMinutesSpent).coerceAtLeast(0L)
    val dailyGoalMet = remainingMinutes <= 5L

    LaunchedEffect(unlocked) {
        showBanner = unlocked.isNotEmpty()
    }

    BackHandler {
        navigateToGoalDetailFromCompletion(
            nav = nav,
            goalId = currentGoalId,
            progressDate = currentProgressDate
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorScheme.background,
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = {
                            navigateToGoalDetailFromCompletion(
                                nav = nav,
                                goalId = currentGoalId,
                                progressDate = currentProgressDate
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DoneGold,
                            contentColor = DoneInk
                        )
                    ) {
                        Text(
                            text = "Continue",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                    }

                    TextButton(
                        onClick = {
                            nav.navigate(MAIN_SCREEN) {
                                popUpTo(MAIN_SCREEN) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text(
                            text = "Back to Home",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.68f)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (showBanner && unlocked.isNotEmpty()) {
                AchievementBanner(
                    achievements = unlocked.map { it.name },
                    onViewAllClick = {
                        showBanner = false
                        nav.navigate(ACHIEVEMENTS_SCREEN)
                    },
                    onDismiss = { showBanner = false }
                )
            }

            // Celebratory header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val badgeColor = if (dailyGoalMet) DoneGreen else DoneGold
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (dailyGoalMet) "DAILY GOAL MET" else "SESSION COMPLETE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = badgeColor
                            )
                        )
                    }
                }

                Text(
                    text = if (dailyGoalMet) "Daily Challenge Completed!" else "Nice Focus Session!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    ),
                    textAlign = TextAlign.Center
                )

                if (!goal?.title.isNullOrBlank()) {
                    Text(
                        text = goal?.title.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DoneGoldSoft.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Hero ring + stats + mascot speech card
            CompletionHeroSection(
                goalDaysCompleted = goal?.progress?.count { it.completed } ?: 0,
                goalTotalDays = (goal?.progress?.size ?: 0).coerceAtLeast(goal?.noOfDays ?: 0),
                streakValue = streakValue,
                sessionDurationMillis = sessionDuration,
                dayMinutesSpent = dayMinutesSpent,
                remainingMinutes = remainingMinutes,
                dailyGoalMet = dailyGoalMet
            )
        }
    }
}

@Composable
private fun AchievementBanner(
    achievements: List<String>,
    onViewAllClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DoneBannerBg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, DoneGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DoneGold.copy(alpha = 0.18f))
                        .border(1.dp, DoneGold.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = DoneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.reward_unlocked),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DoneGoldSoft
                        )
                    )
                    Text(
                        text = "${achievements.size} new ${if (achievements.size == 1) "badge" else "badges"} earned",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Dismiss",
                        tint = colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                achievements.take(3).forEach { name ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = DoneGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onViewAllClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DoneGold,
                        contentColor = DoneInk
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.view_all),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CompletionHeroSection(
    goalDaysCompleted: Int,
    goalTotalDays: Int,
    streakValue: Int,
    sessionDurationMillis: Long,
    dayMinutesSpent: Long,
    remainingMinutes: Long,
    dailyGoalMet: Boolean
) {
    val targetProgress = if (goalTotalDays > 0) {
        (goalDaysCompleted.toFloat() / goalTotalDays.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var animateRing by remember { mutableStateOf(false) }
    LaunchedEffect(targetProgress) {
        animateRing = true
    }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animateRing) targetProgress else 0f,
        animationSpec = tween(durationMillis = 850),
        label = "done_ring_progress"
    )

    val ringColor = if (dailyGoalMet) DoneGreen else DoneGold
    val sessionMinutes = millisecondsToMinutes(sessionDurationMillis)
    val sessionLabel = formatMinutesLabel(sessionMinutes.toLong())
    val todayLabel = formatMinutesLabel(dayMinutesSpent.coerceAtLeast(sessionMinutes.toLong()))
    val streakLabel = if (streakValue == 1) "1 day streak" else "$streakValue days streak"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glowing progress ring + dancing flame mascot
        Box(
            modifier = Modifier
                .size(236.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.22f),
                            ringColor.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Track ring
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier
                    .size(216.dp)
                    .scale(scaleX = -1f, scaleY = 1f),
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round,
                color = ringColor.copy(alpha = 0.16f)
            )
            // Active progress ring
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .size(216.dp)
                    .scale(scaleX = -1f, scaleY = 1f),
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round,
                color = ringColor
            )

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(width = 68.dp, height = 80.dp)
                ) {
                    DancingHeadIcon(modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = streakLabel,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DoneGoldSoft
                    )
                )
                if (goalTotalDays > 0) {
                    Text(
                        text = "$goalDaysCompleted / $goalTotalDays days",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    )
                }
            }
        }

        // Compact stats strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompletionStatCard(
                modifier = Modifier.weight(1f),
                label = "SESSION",
                value = sessionLabel,
                accent = DoneGold
            )
            CompletionStatCard(
                modifier = Modifier.weight(1f),
                label = "TODAY",
                value = todayLabel,
                accent = DoneGoldSoft
            )
            CompletionStatCard(
                modifier = Modifier.weight(1f),
                label = "PROGRESS",
                value = "${(targetProgress * 100).toInt()}%",
                accent = if (dailyGoalMet) DoneGreen else DoneGold
            )
        }

        // Mascot speech bubble card
        val speechMessage = if (dailyGoalMet) {
            "You've met your daily goal! Your streak is burning bright."
        } else {
            "$remainingMinutes min remaining to meet your daily goal. Keep the momentum!"
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = DoneCard,
            border = BorderStroke(1.dp, DoneGold.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DancingSpeechHead(modifier = Modifier.size(48.dp))
                SpokenRevealText(
                    text = speechMessage,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface.copy(alpha = 0.92f),
                        textAlign = TextAlign.Start
                    ),
                    maxLines = 3,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompletionStatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = DoneCard,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface.copy(alpha = 0.55f)
                ),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = accent
                ),
                maxLines = 1
            )
        }
    }
}

private fun formatMinutesLabel(minutes: Long): String {
    return when {
        minutes <= 0L -> "Done"
        minutes >= 60L && minutes % 60L == 0L -> "${minutes / 60L}h"
        minutes > 60L -> "${minutes / 60L}h ${minutes % 60L}m"
        else -> "${minutes}m"
    }
}

@Composable
private fun DancingHeadIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "headDance")
    val rotation by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 900
                -6f at 0
                6f at 260
                -4f at 560
                0f at 900
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 700
                0f at 0
                -8f at 350
                0f at 700
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "bounce"
    )
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 700
                1f at 0
                1.06f at 350
                1f at 700
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )

    Image(
        painter = painterResource(id = R.drawable.main_flame_img),
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
            translationY = bounce
            scaleX = scale
            scaleY = scale
        },
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun DancingSpeechHead(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "speechHeadDance")
    val rotation by transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 850
                -4f at 0
                4f at 280
                -2f at 560
                0f at 850
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "speechHeadRotation"
    )
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 700
                0f at 0
                -6f at 350
                0f at 700
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "speechHeadBounce"
    )
    Image(
        painter = painterResource(id = R.drawable.blob),
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
            translationY = bounce
        }
    )
}

@Composable
private fun SpokenRevealText(
    text: String,
    style: TextStyle,
    maxLines: Int,
    modifier: Modifier = Modifier
) {
    var visibleCount by remember(text) { mutableStateOf(0) }

    LaunchedEffect(text) {
        visibleCount = 0
        while (visibleCount < text.length) {
            delay(22)
            visibleCount++
        }
    }

    val shown = text.take(visibleCount.coerceAtMost(text.length))
    val cursor = if (visibleCount < text.length) "▌" else ""
    Text(
        text = shown + cursor,
        style = style,
        maxLines = maxLines,
        modifier = modifier
    )
}

private fun navigateToGoalDetailFromCompletion(
    nav: NavHostController,
    goalId: Int,
    progressDate: Long
) {
    val destination = if (goalId != -1) {
        "$PROGRESS_SCREEN?goalId=$goalId&progressDate=$progressDate"
    } else {
        MAIN_SCREEN
    }

    nav.navigate(destination) {
        popUpTo(MAIN_SCREEN) {
            inclusive = false
        }
        launchSingleTop = true
    }
}
