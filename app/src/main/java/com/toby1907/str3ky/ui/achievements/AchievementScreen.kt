package com.toby1907.str3ky.ui.achievements

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Badge as MaterialBadge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.toby1907.str3ky.data.Achievement
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.data.User.Companion.DEFAULT
import com.toby1907.str3ky.ui.nav.MAIN_SCREEN
import java.util.Locale

private val GoldAccent = Color(0xFFD9C76F)
private val GoldSoft = Color(0xFFF3E49D)
private val ObsidianInk = Color(0xFF15130B)
private val CardElevated = Color(0xFF211F16)
private val CardSubtle = Color(0xFF1B1911)
private val EarnedGreen = Color(0xFF6EE7B7)
private val WarmFlame = Color(0xFFF59E0B)

private enum class AchievementFilter(val label: String) {
    ALL("All"),
    STREAKS("Streaks"),
    FOCUS_TIME("Focus Time")
}

data class AchievementProgressInfo(
    val progress: Float,
    val remainingText: String,
    val targetLabel: String,
    val isStreak: Boolean
)

private fun computeProgressInfo(user: User, achievement: Achievement): AchievementProgressInfo {
    val def = Achievements.allDefinitions.firstOrNull {
        it.id == achievementIdentity(achievement) || it.name == achievement.name
    }
    return when {
        def?.streakThresholdDays != null -> {
            val target = def.streakThresholdDays
            val progress = (user.longestStreak.toFloat() / target.toFloat()).coerceIn(0f, 1f)
            val remaining = (target - user.longestStreak).coerceAtLeast(0)
            AchievementProgressInfo(
                progress = if (achievement.isUnlocked) 1f else progress,
                remainingText = if (remaining > 0) "$remaining day${if (remaining != 1) "s" else ""} left" else "Goal reached",
                targetLabel = "$target-day streak",
                isStreak = true
            )
        }
        def?.hoursThreshold != null -> {
            val target = def.hoursThreshold
            val progress = (user.totalHoursSpent / target.toDouble()).toFloat().coerceIn(0f, 1f)
            val remaining = (target - user.totalHoursSpent).coerceAtLeast(0.0)
            AchievementProgressInfo(
                progress = if (achievement.isUnlocked) 1f else progress,
                remainingText = if (remaining > 0.05) {
                    String.format(Locale.getDefault(), "%.1fh left", remaining)
                } else {
                    "Goal reached"
                },
                targetLabel = "${target}h focus",
                isStreak = false
            )
        }
        else -> AchievementProgressInfo(
            progress = if (achievement.isUnlocked) 1f else 0f,
            remainingText = "",
            targetLabel = "",
            isStreak = false
        )
    }
}

private fun formatHoursCompact(hours: Double): String {
    return if (hours >= 100.0) {
        String.format(Locale.getDefault(), "%.0fh", hours)
    } else {
        String.format(Locale.getDefault(), "%.1fh", hours)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementScreen(
    navController: NavHostController,
    viewModel: AchievementViewModel = hiltViewModel()
) {
    var showNotifications by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var selectedAchievement by remember { mutableStateOf<Achievement?>(null) }
    val unseen by viewModel.unseenCount.collectAsState()
    val user by viewModel.user.collectAsState()

    val openAchievement: (Achievement) -> Unit = { achievement ->
        selectedAchievement = achievement
        showDialog = true
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Achievements",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(MAIN_SCREEN) {
                                launchSingleTop = true
                            }
                        }
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back_icon),
                            contentDescription = "Back",
                            tint = colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showNotifications = true }) {
                        if (unseen > 0) {
                            BadgedBox(
                                badge = {
                                    MaterialBadge(
                                        containerColor = Color(0xFFEF4444),
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (unseen > 9) "9+" else unseen.toString(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = colorScheme.onSurface
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsNone,
                                contentDescription = "Notifications",
                                tint = colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background
                )
            )
        }
    ) { padding ->
        AchievementScreenContent(
            modifier = Modifier.padding(padding),
            viewModel = viewModel,
            onOpenAchievement = openAchievement
        )

        if (showNotifications) {
            val recent by viewModel.recentUnlocked.collectAsState()
            NotificationsDialog(
                recent = recent,
                onDismiss = { showNotifications = false },
                onOpen = { ach ->
                    showNotifications = false
                    openAchievement(ach)
                },
                onMarkAllRead = {
                    viewModel.markAllSeen()
                    showNotifications = false
                }
            )
        }

        val currentSelected = selectedAchievement
        if (showDialog && currentSelected != null) {
            val progressInfo = user?.let { computeProgressInfo(it, currentSelected) }
            RewardsDialog(
                onDismissRequest = { showDialog = false },
                onConfirmation = {
                    viewModel.markAchievementSeen(
                        currentSelected.achievementId?.ifBlank { currentSelected.name }
                            ?: currentSelected.name
                    )
                    showDialog = false
                },
                dialogTitle = currentSelected.name,
                dialogText = currentSelected.description,
                icon = currentSelected.iconKey.rewardIcon,
                reward = currentSelected,
                progressInfo = progressInfo
            )
        }
    }
}

@Composable
fun AchievementScreenContent(
    modifier: Modifier = Modifier,
    viewModel: AchievementViewModel = hiltViewModel(),
    onOpenAchievement: (Achievement) -> Unit
) {
    val user by viewModel.user.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    var selectedFilter by remember { mutableStateOf(AchievementFilter.ALL) }

    val currentUser = user
    if (currentUser == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GoldAccent)
        }
        return
    }

    val totalCount = achievements.size
    val unlockedCount = achievements.count { it.isUnlocked }
    val newlyUnlocked = achievements.filter { it.isUnlocked && !it.isSeen }

    val enriched = remember(achievements, currentUser) {
        achievements.map { achievement ->
            achievement to computeProgressInfo(currentUser, achievement)
        }
    }

    val filteredAndSorted = remember(enriched, selectedFilter) {
        enriched
            .filter { (_, info) ->
                when (selectedFilter) {
                    AchievementFilter.ALL -> true
                    AchievementFilter.STREAKS -> info.isStreak
                    AchievementFilter.FOCUS_TIME -> !info.isStreak
                }
            }
            .sortedWith(
                compareBy<Pair<Achievement, AchievementProgressInfo>>(
                    { (ach, _) ->
                        when {
                            ach.isUnlocked && !ach.isSeen -> 0
                            ach.isUnlocked -> 1
                            else -> 2
                        }
                    },
                    { (_, info) -> -info.progress }
                )
            )
    }

    val gridRows = remember(filteredAndSorted) { filteredAndSorted.chunked(2) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Trophy Summary & Stats Card
        item(key = "hero_stats") {
            AchievementHeroCard(
                user = currentUser,
                unlockedCount = unlockedCount,
                totalCount = totalCount
            )
        }

        // 2. Ready to Claim spotlight section (only when unclaimed achievements exist)
        if (newlyUnlocked.isNotEmpty()) {
            item(key = "claim_spotlight") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Ready to Claim",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            )
                            Surface(
                                color = GoldAccent.copy(alpha = 0.18f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = newlyUnlocked.size.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (newlyUnlocked.size > 1) {
                            TextButton(
                                onClick = { viewModel.markAllSeen() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "Claim all",
                                    color = GoldAccent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(
                            items = newlyUnlocked,
                            key = { achievementIdentity(it) }
                        ) { achievement ->
                            ClaimSpotlightCard(
                                achievement = achievement,
                                onClick = { onOpenAchievement(achievement) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Trophy Cabinet header + Category Filter Pills
        item(key = "filter_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Trophy Cabinet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    Text(
                        text = if (unlockedCount == totalCount && totalCount > 0) {
                            "All earned!"
                        } else {
                            "Tap any badge for details"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AchievementFilter.entries.forEach { filter ->
                        val isSelected = selectedFilter == filter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) GoldAccent else CardElevated,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) GoldAccent else colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) ObsidianInk else colorScheme.onSurface.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Two-column Trophy Grid (chunked rows inside LazyColumn — no nested scroll conflicts)
        items(
            items = gridRows,
            key = { row -> row.joinToString("_") { achievementIdentity(it.first) } }
        ) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { (achievement, info) ->
                    AchievementGridCard(
                        achievement = achievement,
                        progressInfo = info,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAchievement(achievement) }
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AchievementHeroCard(
    user: User,
    unlockedCount: Int,
    totalCount: Int
) {
    val targetFraction = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 650),
        label = "trophy_progress"
    )

    val heroGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF2B2616),
            Color(0xFF1D1A10)
        )
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .background(heroGradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Your Progress",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (unlockedCount == 0) {
                                "Complete focus sessions to unlock badges"
                            } else if (unlockedCount == totalCount) {
                                "Every trophy unlocked!"
                            } else {
                                "${totalCount - unlockedCount} more to complete your cabinet"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.68f)
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$unlockedCount / $totalCount",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldSoft
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = GoldAccent,
                trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                strokeCap = StrokeCap.Round
            )

            HorizontalDivider(color = colorScheme.onSurface.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroStatColumn(
                    icon = Icons.Filled.Schedule,
                    iconTint = GoldAccent,
                    value = formatHoursCompact(user.totalHoursSpent),
                    label = "Total Focus",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(38.dp)
                        .background(colorScheme.onSurface.copy(alpha = 0.1f))
                )
                HeroStatColumn(
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = GoldSoft,
                    value = "${user.longestStreak}d",
                    label = "Best Streak",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(38.dp)
                        .background(colorScheme.onSurface.copy(alpha = 0.1f))
                )
                HeroStatColumn(
                    icon = Icons.Filled.LocalFireDepartment,
                    iconTint = WarmFlame,
                    value = "${user.currentStreak}d",
                    label = "Current",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStatColumn(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            ),
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colorScheme.onSurface.copy(alpha = 0.65f)
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ClaimSpotlightCard(
    achievement: Achievement,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(268.dp)
            .testTag("reward_${achievement.name}"),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF282313),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BadgeArtwork(
                achievement = achievement,
                size = 56.dp,
                unlocked = true
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = achievement.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tap to claim badge",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = GoldAccent
                    ),
                    maxLines = 1
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = GoldAccent
            ) {
                Text(
                    text = "Claim",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun AchievementGridCard(
    achievement: Achievement,
    progressInfo: AchievementProgressInfo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isUnclaimed = achievement.isUnlocked && !achievement.isSeen
    val isEarned = achievement.isUnlocked && achievement.isSeen
    val containerColor = when {
        isUnclaimed -> Color(0xFF282313)
        isEarned -> CardElevated
        else -> CardSubtle
    }
    val borderColor = when {
        isUnclaimed -> GoldAccent.copy(alpha = 0.8f)
        isEarned -> GoldAccent.copy(alpha = 0.35f)
        else -> colorScheme.onSurface.copy(alpha = 0.08f)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.testTag("reward_${achievement.name}"),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(if (isUnclaimed) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top status badge row
            Box(modifier = Modifier.fillMaxWidth()) {
                if (progressInfo.targetLabel.isNotBlank()) {
                    Text(
                        text = progressInfo.targetLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (achievement.isUnlocked) {
                                GoldAccent
                            } else {
                                colorScheme.onSurface.copy(alpha = 0.52f)
                            },
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.align(Alignment.CenterStart),
                        maxLines = 1
                    )
                }

                when {
                    isUnclaimed -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldAccent,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = ObsidianInk
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    isEarned -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Earned",
                            tint = EarnedGreen,
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.CenterEnd)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = colorScheme.onSurface.copy(alpha = 0.38f),
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.CenterEnd)
                        )
                    }
                }
            }

            // Badge visual pedestal
            BadgeArtwork(
                achievement = achievement,
                size = 76.dp,
                unlocked = achievement.isUnlocked
            )

            // Title
            Text(
                text = achievement.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (achievement.isUnlocked) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurface.copy(alpha = 0.78f)
                    }
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Footer: progress bar for locked, CTA/status for unlocked
            if (!achievement.isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progressInfo.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = GoldAccent,
                        trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                        strokeCap = StrokeCap.Round
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${(progressInfo.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = GoldAccent.copy(alpha = 0.9f)
                            )
                        )
                        Text(
                            text = progressInfo.remainingText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.58f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else if (isUnclaimed) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent
                ) {
                    Text(
                        text = "Tap to Claim",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = EarnedGreen.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Earned",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = EarnedGreen
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeArtwork(
    achievement: Achievement,
    size: Dp,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val grayscaleFilter = remember {
        val matrix = ColorMatrix().apply { setToSaturation(0f) }
        ColorFilter.colorMatrix(matrix)
    }

    val haloBrush = if (unlocked) {
        Brush.radialGradient(
            colors = listOf(
                GoldAccent.copy(alpha = 0.30f),
                GoldAccent.copy(alpha = 0.06f),
                Color.Transparent
            )
        )
    } else {
        Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.Transparent
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(haloBrush)
            .border(
                width = 1.dp,
                color = if (unlocked) GoldAccent.copy(alpha = 0.35f) else colorScheme.onSurface.copy(alpha = 0.08f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        val badgeRes = achievement.badgeDrawableRes
        val iconSize = size * 0.72f
        if (badgeRes != null) {
            Image(
                painter = painterResource(id = badgeRes),
                contentDescription = achievement.name,
                modifier = Modifier
                    .size(iconSize)
                    .alpha(if (unlocked) 1f else 0.42f),
                contentScale = ContentScale.Fit,
                colorFilter = if (unlocked) null else grayscaleFilter
            )
        } else {
            Image(
                imageVector = achievement.iconKey.rewardIcon,
                contentDescription = achievement.name,
                modifier = Modifier
                    .size(size * 0.5f)
                    .alpha(if (unlocked) 1f else 0.45f),
                colorFilter = ColorFilter.tint(if (unlocked) GoldAccent else colorScheme.onSurface)
            )
        }
    }
}

@Composable
fun Badge(
    achievement: Achievement = DEFAULT,
    size: Dp = 72.dp,
    onClick: () -> Unit
) {
    BadgeArtwork(
        achievement = achievement,
        size = size,
        unlocked = achievement.isUnlocked,
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun RewardCard(
    reward: Achievement = DEFAULT,
    width: Dp = 160.dp,
    iconSize: Dp = 56.dp,
    containerColor: Color = CardElevated,
    borderColor: Color? = null,
    progress: Float? = null,
    remainingText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    val info = AchievementProgressInfo(
        progress = progress ?: if (reward.isUnlocked) 1f else 0f,
        remainingText = remainingText.orEmpty(),
        targetLabel = "",
        isStreak = reward.daysRemaining != null
    )
    AchievementGridCard(
        achievement = reward,
        progressInfo = info,
        modifier = Modifier.width(width),
        onClick = { if (enabled) onClick() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
    reward: Achievement,
    progressInfo: AchievementProgressInfo? = null
) {
    val composition by rememberLottieComposition(spec = LottieCompositionSpec.RawRes(R.raw.congrats))
    val animationProgress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = reward.isUnlocked,
        iterations = LottieConstants.IterateForever
    )
    val haptic = LocalHapticFeedback.current
    val isClaimable = reward.isUnlocked && !reward.isSeen

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (reward.isUnlocked) GoldAccent.copy(alpha = 0.45f) else colorScheme.onSurface.copy(alpha = 0.14f)
            ),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header row with status chip and close icon
                Box(modifier = Modifier.fillMaxWidth()) {
                    val statusLabel = when {
                        isClaimable -> "REWARD UNLOCKED"
                        reward.isUnlocked -> "EARNED BADGE"
                        else -> "LOCKED MILESTONE"
                    }
                    val statusColor = when {
                        isClaimable -> GoldAccent
                        reward.isUnlocked -> EarnedGreen
                        else -> colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.15f),
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                letterSpacing = 0.8.sp
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close Dialog",
                            tint = colorScheme.onSurface.copy(alpha = 0.75f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Dedicated badge showcase box (never overlaps title/description)
                Box(
                    modifier = Modifier
                        .size(156.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (reward.isUnlocked) {
                        LottieAnimation(
                            composition = composition,
                            modifier = Modifier.fillMaxSize(),
                            progress = { animationProgress }
                        )
                    }
                    BadgeArtwork(
                        achievement = reward,
                        size = 108.dp,
                        unlocked = reward.isUnlocked
                    )
                }

                // Title & full unclipped description
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = dialogTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center
                    )
                    if (dialogText.isNotBlank()) {
                        Text(
                            text = dialogText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.8f),
                                lineHeight = 20.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Progress indicator when inspecting a locked milestone
                if (!reward.isUnlocked && progressInfo != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = CardSubtle
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = progressInfo.targetLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = colorScheme.onSurface.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "${(progressInfo.progress * 100).toInt()}% • ${progressInfo.remainingText}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoldAccent
                                    )
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressInfo.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = GoldAccent,
                                trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Primary Action Button with high contrast
                if (isClaimable) {
                    Button(
                        onClick = {
                            runCatching {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onConfirmation()
                        },
                        modifier = Modifier
                            .testTag("claim_button")
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = ObsidianInk
                        )
                    ) {
                        Text(
                            text = "Claim Reward",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .testTag("close_button")
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colorScheme.onSurface
                        )
                    ) {
                        Text(
                            text = if (reward.isUnlocked) "Awesome" else "Got it",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsDialog(
    recent: List<Achievement>,
    onDismiss: () -> Unit,
    onOpen: (Achievement) -> Unit,
    onMarkAllRead: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardElevated,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    IconButton(
                        onClick = onDismiss,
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

                if (recent.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "You're all caught up",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = "New achievement unlocks will appear here.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.6f)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recent.forEach { achievement ->
                            Card(
                                onClick = { onOpen(achievement) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSubtle),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BadgeArtwork(
                                        achievement = achievement,
                                        size = 44.dp,
                                        unlocked = true
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = achievement.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = colorScheme.onSurface
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Tap to claim your badge",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = GoldAccent
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (recent.isNotEmpty()) {
                        TextButton(onClick = onMarkAllRead) {
                            Text(text = "Mark all read", color = GoldAccent)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = ObsidianInk
                        )
                    ) {
                        Text(
                            text = "Close",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
