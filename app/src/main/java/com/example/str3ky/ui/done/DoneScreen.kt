package com.example.str3ky.ui.done

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.str3ky.R
import com.example.str3ky.toMinutes
import com.example.str3ky.ui.nav.ACHIEVEMENTS_SCREEN
import com.example.str3ky.ui.nav.MAIN_SCREEN
import com.example.str3ky.ui.nav.PROGRESS_SCREEN
import kotlinx.coroutines.delay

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
    var showBanner by remember { mutableStateOf(unlocked.isNotEmpty()) }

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
        topBar = {},
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                if (showBanner && unlocked.isNotEmpty()) {
                    AchievementBanner(
                        achievements = unlocked.map { it.name },
                        onViewAllClick = {
                            showBanner = false
                            nav.navigate(ACHIEVEMENTS_SCREEN)
                        },
                        onDismiss = { showBanner = false }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = "Daily Challenge Completed!",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight(700),
                        color = colorScheme.onPrimaryContainer,
                    )
                )

                Spacer(modifier = Modifier.padding(24.dp))

                Timer(viewModel = viewModel, sessionDuration = sessionDuration, nav = nav)
            }
        }
    )
}

@Composable
private fun AchievementBanner(
    achievements: List<String>,
    onViewAllClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = colorScheme.primaryContainer,
        contentColor = colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(id = R.string.reward_unlocked),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))

                val list = achievements.take(3)
                for ((index, name) in list.withIndex()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_timer_24),
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = name,
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onPrimaryContainer
                            )
                        )
                    }
                    if (index < list.lastIndex) Spacer(modifier = Modifier.height(2.dp))
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                IconButton(onClick = onDismiss) {
                    Text(
                        text = "✕",
                        style = TextStyle(fontSize = 18.sp, color = colorScheme.onPrimaryContainer)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(onClick = onViewAllClick) {
                    Text(
                        text = stringResource(id = R.string.view_all),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onPrimary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun Timer(
    modifier: Modifier = Modifier,
    viewModel: DoneScreenViewModel,
    sessionDuration: Long,
    nav: NavHostController
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier
                .padding(0.dp)
                .width(235.dp)
                .height(235.dp),
            contentAlignment = Alignment.Center
        ) {

            Box() {

                val daysCompleted = viewModel.goal.value.goal?.progress?.count { it.completed }?:0
                val totalDays =viewModel.goal.value.goal?.noOfDays?:0
                val progress = if (totalDays > 0) daysCompleted.toFloat() / totalDays.toFloat() else 0f

                CircularProgressIndicator(
                    progress = { progress },
                    modifier = modifier
                        .fillMaxSize()
                        .scale(scaleX = -1f, scaleY = 1f),
                    strokeWidth = 16.dp,
                    strokeCap = StrokeCap.Round
                )
                //background
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = modifier
                        .fillMaxSize()
                        .scale(scaleX = -1f, scaleY = 1f),
                    strokeWidth = 16.dp,
                    strokeCap = StrokeCap.Round,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = .25f)
                )
            }
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 70.dp, height = 84.dp)
                ) {
                    DancingHeadIcon(modifier = Modifier.fillMaxSize())
                }
                val streakValue = viewModel.completedStreak.collectAsState()
                val text = if (streakValue.value > 1) {
                    "${streakValue.value} days streak"
                } else {
                    "${streakValue.value} day streak"
                }
                Text(

                    text,
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight(700),
                        color = MaterialTheme.colorScheme.primary,
                    )
                )
            }
        }


        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DancingSpeechHead()
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .width(203.dp)
                    .height(76.dp)
                    .background(
                        color = colorScheme.onPrimary,
                        shape = RoundedCornerShape(size = 8.dp)
                    )
            ) {


                val dayHourSpent = viewModel.dayHourSpent.collectAsState().value.toMinutes()
                val textValue = if (((viewModel.goal.value.goal?.focusSet?.toMinutes()
                        ?.minus(dayHourSpent)) ?: 0) <= 5
                ){
                    "You've met your daily goal!"
                }
                else "${viewModel.goal.value.goal?.focusSet?.toMinutes()?.minus(dayHourSpent)?:0} remaining to meet your daily goal"
                SpokenRevealText(
                    text = textValue,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                        color = colorScheme.primary,
                        textAlign = TextAlign.Start,
                    ),
                    maxLines = 3,
                )
            }
        }
        Button(modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(size = 4.dp)
            ),
                onClick = {
                    navigateToGoalDetailFromCompletion(
                        nav = nav,
                        goalId = viewModel.currentGoalId.value,
                        progressDate = viewModel.progressDate.value
                    )
                }) {
                Text(text = "Continue",
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                    )
                )
        }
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
        contentDescription = "",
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
        contentDescription = "",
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
    maxLines: Int
) {
    var visibleCount by remember(text) { mutableStateOf(0) }

    LaunchedEffect(text) {
        visibleCount = 0
        while (visibleCount < text.length) {
            delay(25)
            visibleCount++
        }
    }

    val shown = text.take(visibleCount.coerceAtMost(text.length))
    val cursor = if (visibleCount < text.length) "▌" else ""
    Text(
        text = shown + cursor,
        style = style,
        maxLines = maxLines,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
