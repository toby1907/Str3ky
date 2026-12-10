package com.toby1907.str3ky.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.toby1907.str3ky.R
import kotlinx.coroutines.launch

private val GoldAccent = Color(0xFFD9C76F)
private val GoldSoft = Color(0xFFF3E49D)
private val ObsidianBg = Color(0xFF15130B)
private val CardElevated = Color(0xFF211F16)
private val EarnedGreen = Color(0xFF6EE7B7)
private val WarmFlame = Color(0xFFF59E0B)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingOverlay(
    onStartHomeTour: () -> Unit,
    onSkipAll: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var notificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            notificationsEnabled = granted || NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    )

    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1D1A10), ObsidianBg, ObsidianBg)
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: brand label + Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Str3ky",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                }

                TextButton(onClick = onSkipAll) {
                    Text(
                        text = "Skip",
                        color = colorScheme.onSurface.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Swipeable onboarding slides
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> OnboardingSlideLayout(
                        eyebrow = "DAILY CHALLENGES",
                        title = "Build Unbreakable Streaks",
                        subtitle = "Turn your goals into structured daily challenges. Pick your active days, daily focus duration, and streak length in seconds."
                    ) {
                        StreakIllustrationCard()
                    }

                    1 -> OnboardingSlideLayout(
                        eyebrow = "DEEP FOCUS",
                        title = "Stay Locked In Anywhere",
                        subtitle = "Run distraction-free focus & break sessions. Switch apps anytime — Str3ky stays with you in Picture-in-Picture and live notifications."
                    ) {
                        FocusIllustrationCard()
                    }

                    2 -> OnboardingSlideLayout(
                        eyebrow = "TROPHY CABINET",
                        title = "Unlock Badges as You Grow",
                        subtitle = "Every focused minute builds your total hours and longest streak, unlocking collectible medals and trophies along the way."
                    ) {
                        TrophyIllustrationCard()
                    }

                    else -> OnboardingSlideLayout(
                        eyebrow = "REMINDERS & ALERTS",
                        title = "Never Miss a Session",
                        subtitle = "Allow notifications so Str3ky can nudge you at your chosen reminder time, display live timer controls, and celebrate completed sessions."
                    ) {
                        NotificationOptInCard(
                            notificationsEnabled = notificationsEnabled,
                            onEnableClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsEnabled = true
                                }
                            }
                        )
                    }
                }
            }

            // Pager dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                repeat(4) { idx ->
                    val selected = pagerState.currentPage == idx
                    val width by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        label = "dot_width"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) GoldAccent else colorScheme.onSurface.copy(alpha = 0.24f),
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            // Bottom CTA controls
            val isLastPage = pagerState.currentPage == 3
            Button(
                onClick = {
                    if (isLastPage) {
                        onStartHomeTour()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = ObsidianBg
                )
            ) {
                Text(
                    text = if (isLastPage) "Take a Quick Home Tour" else "Next",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (isLastPage) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onSkipAll,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Jump straight into Str3ky",
                        color = colorScheme.onSurface.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun OnboardingSlideLayout(
    eyebrow: String,
    title: String,
    subtitle: String,
    illustration: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        illustration()

        Spacer(modifier = Modifier.height(28.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = GoldAccent.copy(alpha = 0.14f)
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colorScheme.onSurface.copy(alpha = 0.76f),
                lineHeight = 22.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun StreakIllustrationCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardElevated,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(WarmFlame.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
                    .border(1.dp, GoldAccent.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(38.dp)
                )
            }

            // Mini 7-day streak strip preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val days = listOf("M", "T", "W", "T", "F", "S", "S")
                days.forEachIndexed { idx, day ->
                    val filled = idx < 5
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (filled) GoldAccent else colorScheme.onSurface.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (filled) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusIllustrationCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardElevated,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.1f))
                    .border(4.dp, GoldAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "25:00",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "FOCUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldAccent,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianBg,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureInPictureAlt,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Auto Picture-in-Picture & live controls",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colorScheme.onSurface.copy(alpha = 0.85f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TrophyIllustrationCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardElevated,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val badges = listOf(
                    R.drawable.medal_bronze,
                    R.drawable.medal_gold,
                    R.drawable.trophy_cup
                )
                badges.forEachIndexed { idx, resId ->
                    val size = if (idx == 1) 76.dp else 58.dp
                    Box(
                        modifier = Modifier
                            .size(size)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = if (idx == 1) 0.18f else 0.1f))
                            .border(
                                1.dp,
                                GoldAccent.copy(alpha = if (idx == 1) 0.5f else 0.25f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = null,
                            modifier = Modifier.size(size * 0.72f),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "6 streak & focus milestones to collect",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = GoldSoft
                    )
                )
            }
        }
    }
}

@Composable
private fun NotificationOptInCard(
    notificationsEnabled: Boolean,
    onEnableClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardElevated,
        border = BorderStroke(
            1.dp,
            if (notificationsEnabled) EarnedGreen.copy(alpha = 0.45f) else GoldAccent.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        (if (notificationsEnabled) EarnedGreen else GoldAccent).copy(alpha = 0.15f)
                    )
                    .border(
                        1.dp,
                        (if (notificationsEnabled) EarnedGreen else GoldAccent).copy(alpha = 0.45f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (notificationsEnabled) Icons.Rounded.CheckCircle else Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = if (notificationsEnabled) EarnedGreen else GoldAccent,
                    modifier = Modifier.size(36.dp)
                )
            }

            if (notificationsEnabled) {
                Text(
                    text = "Notifications are enabled",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = EarnedGreen
                    )
                )
            } else {
                OutlinedButton(
                    onClick = onEnableClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldSoft)
                ) {
                    Text(
                        text = "Enable Notifications",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Optional — you can also change this anytime in Settings",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = colorScheme.onSurface.copy(alpha = 0.58f)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
