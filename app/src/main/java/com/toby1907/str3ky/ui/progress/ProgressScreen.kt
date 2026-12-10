package com.toby1907.str3ky.ui.progress

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.toby1907.str3ky.R
import com.toby1907.str3ky.convertCalendarDayOfWeekToStrings
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import com.toby1907.str3ky.millisecondsToMinutes
import com.toby1907.str3ky.toStartOfDayMillis
import com.toby1907.str3ky.ui.nav.MAIN_SCREEN
import com.toby1907.str3ky.ui.nav.SESSION_SETTINGS_SCREEN
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val ProgressGold = Color(0xFFD9C76F)
private val ProgressGoldSoft = Color(0xFFF3E49D)
private val ProgressInk = Color(0xFF15130B)
private val ProgressCard = Color(0xFF211F16)
private val ProgressCardSubtle = Color(0xFF17150E)
private val ProgressUpcoming = Color(0xFF1D1B13)
private val ProgressGreen = Color(0xFF6EE7B7)
private val ProgressFlame = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(viewModel: ProgressScreenViewModel = hiltViewModel(), nav: NavHostController) {
    val goal = viewModel.goalState.value.goal
    val title = viewModel.goalName.value.goalName.ifBlank { "Challenge Progress" }
    val rawColor = Color(viewModel.goalColor.value)
    val accentColor = if (rawColor.alpha < 0.2f) ProgressGold else rawColor
    val sortedProgress = remember(viewModel.progress.value) {
        viewModel.progress.value.sortedBy { it.date }
    }
    val todayStart = remember { System.currentTimeMillis().toStartOfDayMillis() }
    val showMessage = viewModel.showAttemptedNotCompletedMessage.value
    val remainingTime = viewModel.remainingTimeToCompleteDailyGoal.value

    val todayEntry = remember(sortedProgress, todayStart) {
        sortedProgress.find { it.date.toStartOfDayMillis() == todayStart }
    }
    val nextUpcomingEntry = remember(sortedProgress, todayStart) {
        sortedProgress.firstOrNull { it.date.toStartOfDayMillis() > todayStart && !it.completed }
    }
    val completedDays = remember(sortedProgress) { sortedProgress.count { it.completed } }
    val totalDays = sortedProgress.size.coerceAtLeast(goal?.noOfDays ?: 0)
    val bestStreak = remember(sortedProgress) { computeStreak(sortedProgress) }

    val startTodaySession: () -> Unit = {
        todayEntry?.let { entry ->
            nav.navigate(
                "$SESSION_SETTINGS_SCREEN?goalId=${viewModel.goalId.value}" +
                    "&focusTime=${viewModel.focusTime.value.totalTime}" +
                    "&progressDate=${entry.date}"
            )
        }
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!nav.popBackStack()) {
                                nav.navigate(MAIN_SCREEN)
                            }
                        }
                    ) {
                        Icon(
                            modifier = Modifier.padding(6.dp),
                            painter = painterResource(id = R.drawable.arrow_back_icon),
                            contentDescription = "Back",
                            tint = colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    actionIconContentColor = colorScheme.onSurface,
                    titleContentColor = colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (todayEntry != null && !todayEntry.completed) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = colorScheme.background,
                    border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = startTodaySession,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProgressGold,
                                contentColor = ProgressInk
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showMessage && remainingTime > 0) {
                                    "Resume Today's Session ($remainingTime min left)"
                                } else {
                                    "Start Today's Session"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ChallengeSummaryCard(
                description = goal?.description.orEmpty(),
                accentColor = accentColor,
                completedDays = completedDays,
                totalDays = totalDays,
                streakDays = bestStreak,
                focusMillis = viewModel.focusTime.value.totalTime,
                occurrence = goal?.occurrence,
                alarmTime = viewModel.alarmTime.value.alarmTime
            )

            AttemptedNotCompletedMessage(
                isVisible = showMessage && remainingTime > 0,
                remainingTimeMinutes = remainingTime,
                onResumeClick = if (todayEntry != null && !todayEntry.completed) startTodaySession else null
            )

            TodayStatusBanner(
                todayEntry = todayEntry,
                nextUpcomingEntry = nextUpcomingEntry,
                showAttemptedBanner = showMessage && remainingTime > 0
            )

            TableProgress(
                progress = sortedProgress,
                modifier = Modifier.fillMaxWidth(),
                currentDate = todayStart,
                accentColor = accentColor,
                nav = nav,
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ChallengeSummaryCard(
    description: String,
    accentColor: Color,
    completedDays: Int,
    totalDays: Int,
    streakDays: Int,
    focusMillis: Long,
    occurrence: OccurrenceSelection?,
    alarmTime: Long?
) {
    val fraction = if (totalDays > 0) (completedDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(550),
        label = "challenge_progress"
    )
    val percent = (fraction * 100).toInt()
    val focusMinutes = millisecondsToMinutes(focusMillis)
    val focusLabel = when {
        focusMinutes <= 0 -> "Flexible"
        focusMinutes >= 60 && focusMinutes % 60 == 0 -> "${focusMinutes / 60}h / day"
        focusMinutes > 60 -> "${focusMinutes / 60}h ${focusMinutes % 60}m"
        else -> "${focusMinutes}m / day"
    }
    val scheduleLabel = when (occurrence?.dayOption) {
        Occurrence.DAILY, null -> "Daily"
        Occurrence.DAILY_WITHOUT_WEEKEND -> "Weekdays"
        Occurrence.CUSTOM -> {
            val count = occurrence.selectedDays.size
            if (count == 0 || count == 7) "Daily" else "${count}d / week"
        }
    }
    val reminderLabel = remember(alarmTime) {
        alarmTime?.let { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(it)) }
    }

    val heroGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B2616), Color(0xFF1D1A10))
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .background(heroGradient)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        text = if (fraction >= 1f) "CHALLENGE COMPLETE" else "OVERALL PROGRESS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (fraction >= 1f) ProgressGreen else ProgressGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    )
                    Text(
                        text = "$completedDays of $totalDays days completed",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    if (description.isNotBlank()) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.68f)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ProgressFlame.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ProgressFlame.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = ProgressFlame,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${streakDays}d",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ProgressGoldSoft
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                LinearProgressIndicator(
                    progress = { animatedFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (fraction >= 1f) ProgressGreen else accentColor,
                    trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${(totalDays - completedDays).coerceAtLeast(0)} days left",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.62f)
                        )
                    )
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (fraction >= 1f) ProgressGreen else ProgressGold
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressInfoPill(icon = Icons.Outlined.Timer, text = focusLabel)
                ProgressInfoPill(icon = Icons.Outlined.CalendarMonth, text = scheduleLabel)
                if (reminderLabel != null) {
                    ProgressInfoPill(icon = Icons.Outlined.Alarm, text = reminderLabel)
                }
            }
        }
    }
}

@Composable
private fun ProgressInfoPill(
    icon: ImageVector,
    text: String
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = ProgressCardSubtle
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ProgressGold.copy(alpha = 0.88f),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colorScheme.onSurface.copy(alpha = 0.84f),
                    fontSize = 11.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TodayStatusBanner(
    todayEntry: DayProgress?,
    nextUpcomingEntry: DayProgress?,
    showAttemptedBanner: Boolean
) {
    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    when {
        todayEntry?.completed == true -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ProgressGreen.copy(alpha = 0.11f),
                border = BorderStroke(1.dp, ProgressGreen.copy(alpha = 0.38f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ProgressGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Today's goal is complete!",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ProgressGreen
                            )
                        )
                        val nextLabel = nextUpcomingEntry?.let {
                            "Next session on ${dateFormatter.format(Date(it.date))}"
                        } ?: "You've finished every scheduled day!"
                        Text(
                            text = nextLabel,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.72f)
                            )
                        )
                    }
                }
            }
        }
        todayEntry == null && !showAttemptedBanner -> {
            val nextLabel = nextUpcomingEntry?.let {
                "Rest day — next session on ${dateFormatter.format(Date(it.date))}"
            } ?: "No session scheduled for today."
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ProgressCard,
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Text(
                    text = nextLabel,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colorScheme.onSurface.copy(alpha = 0.76f)
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
fun AttemptedNotCompletedMessage(
    isVisible: Boolean,
    remainingTimeMinutes: Long,
    onResumeClick: (() -> Unit)? = null
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 450, delayMillis = 120)) +
            slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight / 4 },
                animationSpec = tween(durationMillis = 450, delayMillis = 120)
            ),
        exit = fadeOut(animationSpec = tween(durationMillis = 250)) +
            slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight / 4 },
                animationSpec = tween(durationMillis = 250)
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onResumeClick != null) Modifier.clickable(onClick = onResumeClick) else Modifier),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2A2313),
            border = BorderStroke(1.dp, ProgressFlame.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ProgressFlame.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = ProgressFlame,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Almost there!",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = ProgressGoldSoft
                        )
                    )
                    Text(
                        text = "Just $remainingTimeMinutes min more to complete today's goal.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.85f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TableProgress(
    progress: List<DayProgress>,
    modifier: Modifier,
    currentDate: Long,
    nav: NavHostController,
    viewModel: ProgressScreenViewModel,
    accentColor: Color = ProgressGold
) {
    val composition by rememberLottieComposition(spec = LottieCompositionSpec.RawRes(R.raw.pulsing))
    val animationProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )
    val todayStart = remember(currentDate) { currentDate.toStartOfDayMillis() }
    val columns = 5
    val rows = remember(progress) { progress.chunked(columns) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = ProgressCard,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daily Progress",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                )
                Text(
                    text = "Tap today to focus",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ProgressGold.copy(alpha = 0.85f)
                    )
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { dayProgress ->
                            val dayStart = dayProgress.date.toStartOfDayMillis()
                            val cal = Calendar.getInstance().apply { timeInMillis = dayProgress.date }
                            val weekdayLabel = convertCalendarDayOfWeekToStrings(
                                cal.get(Calendar.DAY_OF_WEEK)
                            ).take(2)
                            val dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString()
                            val isToday = dayStart == todayStart
                            val isPastMissed = dayStart < todayStart && !dayProgress.completed

                            DayProgressTile(
                                modifier = Modifier.weight(1f),
                                weekdayLabel = weekdayLabel,
                                dayNumber = dayNumber,
                                isToday = isToday,
                                isCompleted = dayProgress.completed,
                                isPastMissed = isPastMissed,
                                accentColor = accentColor,
                                lottieComposition = composition,
                                lottieProgress = animationProgress,
                                onClick = {
                                    if (isToday && !dayProgress.completed) {
                                        nav.navigate(
                                            "$SESSION_SETTINGS_SCREEN?goalId=${viewModel.goalId.value}" +
                                                "&focusTime=${viewModel.focusTime.value.totalTime}" +
                                                "&progressDate=${dayProgress.date}"
                                        )
                                    }
                                }
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressLegendItem(color = ProgressGreen, label = "Done")
                ProgressLegendItem(color = ProgressGold, label = "Today")
                ProgressLegendItem(color = Color(0xFF474338), label = "Upcoming")
                ProgressLegendItem(color = Color(0xFF2A2720), label = "Missed")
            }
        }
    }
}

@Composable
private fun DayProgressTile(
    modifier: Modifier = Modifier,
    weekdayLabel: String,
    dayNumber: String,
    isToday: Boolean,
    isCompleted: Boolean,
    isPastMissed: Boolean,
    accentColor: Color,
    lottieComposition: com.airbnb.lottie.LottieComposition?,
    lottieProgress: Float,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCompleted -> ProgressGreen.copy(alpha = 0.18f)
        isToday -> ProgressGold
        isPastMissed -> ProgressCardSubtle
        else -> ProgressUpcoming
    }
    val borderColor = when {
        isCompleted -> ProgressGreen.copy(alpha = 0.7f)
        isToday -> ProgressGoldSoft
        isPastMissed -> colorScheme.onSurface.copy(alpha = 0.05f)
        else -> accentColor.copy(alpha = 0.18f)
    }
    val primaryTextColor = when {
        isToday -> if (ProgressGold.luminance() > 0.5f) ProgressInk else Color.White
        isCompleted -> ProgressGreen
        isPastMissed -> colorScheme.onSurface.copy(alpha = 0.34f)
        else -> colorScheme.onSurface.copy(alpha = 0.85f)
    }
    val secondaryTextColor = when {
        isToday -> ProgressInk.copy(alpha = 0.78f)
        isCompleted -> ProgressGreen.copy(alpha = 0.82f)
        isPastMissed -> colorScheme.onSurface.copy(alpha = 0.28f)
        else -> colorScheme.onSurface.copy(alpha = 0.52f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isToday) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (isToday && !isCompleted) Modifier.clickable(onClick = onClick) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isToday && !isCompleted) {
            LottieAnimation(
                composition = lottieComposition,
                progress = { lottieProgress },
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = weekdayLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryTextColor
                ),
                maxLines = 1
            )

            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = ProgressGreen,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = dayNumber,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor
                    ),
                    maxLines = 1
                )
            }

            if (isCompleted) {
                Text(
                    text = dayNumber,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        color = secondaryTextColor
                    ),
                    maxLines = 1
                )
            } else if (isToday) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(ProgressInk)
                )
            } else {
                Spacer(modifier = Modifier.height(5.dp))
            }
        }
    }
}

@Composable
private fun ProgressLegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                color = colorScheme.onSurface.copy(alpha = 0.65f)
            )
        )
    }
}

private fun computeStreak(sortedProgress: List<DayProgress>): Int {
    var current = 0
    var maxStreak = 0
    for (entry in sortedProgress) {
        if (entry.completed) {
            current++
            if (current > maxStreak) maxStreak = current
        } else {
            current = 0
        }
    }
    return maxStreak
}
