package com.toby1907.str3ky.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.toby1907.str3ky.R
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.millisecondsToMinutes
import com.toby1907.str3ky.toStartOfDayMillis
import com.toby1907.str3ky.ui.achievements.AchievementBanner
import com.toby1907.str3ky.ui.achievements.AchievementViewModel
import com.toby1907.str3ky.ui.add_challenge_screen.AddScreenViewModel
import com.toby1907.str3ky.ui.add_challenge_screen.InlineAddChallengeSheet
import com.toby1907.str3ky.ui.add_challenge_screen.UiEvent
import com.toby1907.str3ky.ui.main.components.EmptyChallengesState
import com.toby1907.str3ky.ui.main.components.OrderSection
import com.toby1907.str3ky.ui.nav.ACHIEVEMENTS_SCREEN
import com.toby1907.str3ky.ui.nav.PROGRESS_SCREEN
import com.toby1907.str3ky.ui.nav.SETTINGS_SCREEN
import com.toby1907.str3ky.ui.onboarding.HomeSpotlightTour
import com.toby1907.str3ky.ui.onboarding.HomeTourTarget
import com.toby1907.str3ky.ui.onboarding.OnboardingOverlay
import com.toby1907.str3ky.ui.snackbar.ObserveAsEvents
import com.toby1907.str3ky.ui.snackbar.SnackbarController
import com.toby1907.str3ky.ui.snackbar.SnackbarEvent
import com.toby1907.str3ky.use_case.GoalsEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HomeGold = Color(0xFFD9C76F)
private val HomeGoldSoft = Color(0xFFF3E49D)
private val HomeObsidian = Color(0xFF15130B)
private val HomeCard = Color(0xFF211F16)
private val HomeCardSubtle = Color(0xFF1A1810)
private val HomeGreen = Color(0xFF6EE7B7)
private val HomeFlame = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    viewModel: MainScreenViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val addViewModel: AddScreenViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()
    var showInlineAddSheet by remember { mutableStateOf(false) }
    var goalPendingDeletion by remember { mutableStateOf<Goal?>(null) }
    val achievementVM: AchievementViewModel = hiltViewModel()
    val unseen by achievementVM.unseenCount.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    val homeTourCompleted by viewModel.homeTourCompleted.collectAsState()
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    var tourTargets by remember { mutableStateOf<Map<HomeTourTarget, Rect>>(emptyMap()) }

    fun recordTourTarget(target: HomeTourTarget, boundsInRoot: Rect) {
        val localRect = boundsInRoot.translate(-rootOffset.x, -rootOffset.y)
        if (tourTargets[target] != localRect) {
            tourTargets = tourTargets + (target to localRect)
        }
    }

    LaunchedEffect(Unit) {
        addViewModel.eventFlow.collectLatest { event ->
            when (event) {
                UiEvent.SaveNote -> {
                    showInlineAddSheet = false
                    addViewModel.resetDraft()
                }
                is UiEvent.ShowSnackbar -> scope.launch {
                    addViewModel.showSnackbar()
                }
            }
        }
    }

    ObserveAsEvents(flow = SnackbarController.events) { event ->
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.action?.name,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.action?.action?.invoke()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                rootOffset = coordinates.positionInRoot()
            }
    ) {
        Scaffold(
            containerColor = colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        addViewModel.resetDraft()
                        showInlineAddSheet = true
                    },
                    containerColor = HomeGold,
                    contentColor = HomeObsidian,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.onGloballyPositioned { coords ->
                        recordTourTarget(HomeTourTarget.ADD_FAB, coords.boundsInRoot())
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add challenge",
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            topBar = {
                TopAppBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(0.dp),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(HomeGold.copy(alpha = 0.16f))
                                    .border(1.dp, HomeGold.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = HomeGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Str3ky",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            )
                        }
                    },
                    actions = {
                        // Trophy icon with badge
                        IconButton(
                            onClick = {
                                navController.navigate(ACHIEVEMENTS_SCREEN)
                                achievementVM.markAllSeen()
                            },
                            modifier = Modifier.onGloballyPositioned { coords ->
                                recordTourTarget(HomeTourTarget.ACHIEVEMENTS, coords.boundsInRoot())
                            }
                        ) {
                            if (unseen > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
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
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = "Achievements",
                                        tint = HomeGold
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Achievements",
                                    tint = colorScheme.onSurface
                                )
                            }
                        }

                        // Sort toggle
                        IconButton(onClick = { viewModel.onEvent(GoalsEvent.ToggleOrderSection) }) {
                            Icon(
                                painter = painterResource(id = R.drawable.sorting_icon),
                                contentDescription = "Sort challenges",
                                tint = if (state.isOrderSectionVisible) HomeGold else colorScheme.onSurface
                            )
                        }

                        // Overflow menu
                        var menuExpanded by remember { mutableStateOf(false) }
                        val menuScrollState = rememberScrollState()

                        Box(modifier = Modifier.wrapContentSize(Alignment.TopEnd)) {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    recordTourTarget(HomeTourTarget.MORE_MENU, coords.boundsInRoot())
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More options"
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                scrollState = menuScrollState,
                                modifier = Modifier.background(HomeCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Achievements", color = colorScheme.onSurface) },
                                    onClick = {
                                        menuExpanded = false
                                        navController.navigate(ACHIEVEMENTS_SCREEN)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = HomeGold
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings", color = colorScheme.onSurface) },
                                    onClick = {
                                        menuExpanded = false
                                        navController.navigate(SETTINGS_SCREEN)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Settings,
                                            contentDescription = null,
                                            tint = colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.background,
                        actionIconContentColor = colorScheme.onSurface,
                        titleContentColor = colorScheme.onSurface
                    )
                )
            },
            content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Global achievement banner (shows recently unlocked trophies)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.TopCenter)
                            .padding(horizontal = 16.dp)
                            .clickable {
                                navController.navigate(ACHIEVEMENTS_SCREEN)
                                achievementVM.markAllSeen()
                            }
                            .semantics { contentDescription = "Achievement notification" }
                    ) {
                        AchievementBanner(viewModel = achievementVM)
                    }

                    AnimatedVisibility(
                        visible = state.isOrderSectionVisible,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        OrderSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            noteOrder = state.goalOrder,
                            onOrderChange = {
                                viewModel.onEvent(GoalsEvent.Order(it))
                            }
                        )
                    }

                    when {
                        state.isLoading -> {
                            HomeLoadingPlaceholder()
                        }
                        state.goals.isEmpty() -> {
                            EmptyChallengesState(
                                onAddClick = {
                                    addViewModel.resetDraft()
                                    showInlineAddSheet = true
                                },
                                onTemplateSelected = { template ->
                                    addViewModel.applyStarterTemplate(
                                        title = template.title,
                                        description = template.description,
                                        focusMinutes = template.focusMinutes,
                                        noOfDays = template.noOfDays
                                    )
                                    showInlineAddSheet = true
                                }
                            )
                        }
                        else -> {
                        val todayStart = remember { System.currentTimeMillis().toStartOfDayMillis() }
                        val todayScheduledCount = remember(state.goals, todayStart) {
                            state.goals.count { goal ->
                                goal.progress.any { it.date.toStartOfDayMillis() == todayStart }
                            }
                        }
                        val todayDoneCount = remember(state.goals, todayStart) {
                            state.goals.count { goal ->
                                goal.progress.any { it.date.toStartOfDayMillis() == todayStart && it.completed }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 92.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "momentum_summary") {
                                TodayMomentumCard(
                                    user = currentUser,
                                    totalChallenges = state.goals.size,
                                    todayScheduledCount = todayScheduledCount,
                                    todayDoneCount = todayDoneCount,
                                    onAchievementsClick = {
                                        navController.navigate(ACHIEVEMENTS_SCREEN)
                                    }
                                )
                            }

                            item(key = "challenges_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Active Challenges",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = "${state.goals.size} total",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                            }

                            items(
                                items = state.goals,
                                key = { goal -> goal.id ?: goal.hashCode() }
                            ) { goal ->
                                ChallengListItem(
                                    item = goal,
                                    navController = navController,
                                    onEditClick = {
                                        addViewModel.beginEdit(goal)
                                        showInlineAddSheet = true
                                    },
                                    onArchiveSwipe = {
                                        scope.launch {
                                            SnackbarController.sendEvent(
                                                SnackbarEvent(message = "Archive is coming soon.")
                                            )
                                        }
                                    },
                                    onDeleteClick = {
                                        goalPendingDeletion = goal
                                    }
                                )
                            }
                        }
                        }
                    }
                }
            }
        )

        if (onboardingCompleted == false) {
            OnboardingOverlay(
                onStartHomeTour = { viewModel.completeOnboarding(skipHomeTour = false) },
                onSkipAll = { viewModel.completeOnboarding(skipHomeTour = true) }
            )
        } else if (onboardingCompleted == true && homeTourCompleted == false && !showInlineAddSheet) {
            HomeSpotlightTour(
                targetBounds = tourTargets,
                onFinish = { viewModel.completeHomeTour() }
            )
        }
    }

    if (showInlineAddSheet) {
        InlineAddChallengeSheet(
            viewModel = addViewModel,
            onDismissRequest = {
                showInlineAddSheet = false
                addViewModel.resetDraft()
            }
        )
    }

    if (goalPendingDeletion != null) {
        AlertDialog(
            onDismissRequest = { goalPendingDeletion = null },
            containerColor = HomeCard,
            title = {
                Text(
                    text = "Delete challenge?",
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This challenge will be removed. You can undo from the snackbar right after.",
                    color = colorScheme.onSurface.copy(alpha = 0.78f)
                )
            },
            dismissButton = {
                TextButton(onClick = { goalPendingDeletion = null }) {
                    Text("Cancel", color = colorScheme.onSurface.copy(alpha = 0.8f))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val selected = goalPendingDeletion
                    if (selected != null) {
                        viewModel.onEvent(GoalsEvent.DeleteGoal(selected))
                        viewModel.showDeleteSnackbar()
                    }
                    goalPendingDeletion = null
                }) {
                    Text("Delete", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun HomeLoadingPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp),
            shape = RoundedCornerShape(20.dp),
            color = HomeCard.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, HomeGold.copy(alpha = 0.1f))
        ) {}

        repeat(2) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp),
                shape = RoundedCornerShape(18.dp),
                color = HomeCard.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.05f))
            ) {}
        }
    }
}

@Composable
private fun TodayMomentumCard(
    user: User?,
    totalChallenges: Int,
    todayScheduledCount: Int,
    todayDoneCount: Int,
    onAchievementsClick: () -> Unit
) {
    val dateLabel = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }
    val denominator = if (todayScheduledCount > 0) todayScheduledCount else totalChallenges
    val targetFraction = if (denominator > 0) {
        (todayDoneCount.toFloat() / denominator.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(550),
        label = "today_momentum"
    )
    val streak = user?.currentStreak ?: 0
    val hoursText = String.format(Locale.getDefault(), "%.1fh focused", user?.totalHoursSpent ?: 0.0)

    val heroGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B2616), Color(0xFF1D1A10))
    )

    Surface(
        onClick = onAchievementsClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, HomeGold.copy(alpha = 0.28f))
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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dateLabel.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = HomeGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    )
                    Text(
                        text = if (denominator > 0 && todayDoneCount >= denominator) {
                            "All caught up for today!"
                        } else if (todayDoneCount > 0) {
                            "$todayDoneCount of $denominator done today"
                        } else {
                            "Keep your momentum going"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    )
                }

                // Current streak pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HomeFlame.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, HomeFlame.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Current streak",
                            tint = HomeFlame,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${streak}d",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = HomeGoldSoft
                            )
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = if (targetFraction >= 1f) HomeGreen else HomeGold,
                trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hoursText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                )
                Text(
                    text = "View trophies →",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = HomeGold,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
fun ChallengListItem(
    item: Goal,
    navController: NavHostController,
    onEditClick: () -> Unit,
    onArchiveSwipe: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var actionsVisible by remember(item.id) { mutableStateOf(false) }
    var cardMenuExpanded by remember(item.id) { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { target ->
            when (target) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onArchiveSwipe()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    actionsVisible = true
                    false
                }
                SwipeToDismissBoxValue.Settled -> true
            }
        }
    )

    LaunchedEffect(actionsVisible) {
        if (actionsVisible) {
            delay(3000)
            actionsVisible = false
        }
    }

    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val todayStart = remember { System.currentTimeMillis().toStartOfDayMillis() }

    val accentColor = remember(item.color) {
        val raw = Color(item.color)
        if (raw.alpha < 0.2f) HomeGold else raw
    }
    val completedDays = item.progress.count { it.completed }
    val totalDays = item.progress.size.coerceAtLeast(item.noOfDays.coerceAtLeast(1))
    val progressFraction = (completedDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    val isDoneToday = item.progress.any { it.date.toStartOfDayMillis() == todayStart && it.completed }
    val isScheduledToday = item.progress.any { it.date.toStartOfDayMillis() == todayStart }

    val focusMinutes = millisecondsToMinutes(item.focusSet)
    val focusLabel = when {
        focusMinutes <= 0 -> null
        focusMinutes >= 60 && focusMinutes % 60 == 0 -> "${focusMinutes / 60}h"
        focusMinutes > 60 -> "${focusMinutes / 60}h ${focusMinutes % 60}m"
        else -> "${focusMinutes}m"
    }
    val scheduleLabel = when (item.occurrence.dayOption) {
        Occurrence.DAILY -> "Daily"
        Occurrence.DAILY_WITHOUT_WEEKEND -> "Weekdays"
        Occurrence.CUSTOM -> {
            val count = item.occurrence.selectedDays.size
            if (count == 0 || count == 7) "Daily" else "${count}d/wk"
        }
    }
    val reminderLabel = item.alarmTime?.let { formatter.format(Date(it)) }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> HomeGold.copy(alpha = 0.2f)
                SwipeToDismissBoxValue.EndToStart -> Color(0xFF3A1E1E)
                else -> Color.Transparent
            }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Arrangement.Start
                    else -> Arrangement.End
                }
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Icon(
                            imageVector = Icons.Outlined.Archive,
                            contentDescription = "Archive challenge",
                            tint = HomeGold
                        )
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = onEditClick) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit challenge",
                                    tint = colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = onDeleteClick) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete challenge",
                                    tint = Color(0xFFEF4444)
                                )
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .combinedClickable(
                    onClick = {
                        navController.navigate(PROGRESS_SCREEN + "?goalId=${item.id}")
                    },
                    onLongClick = { actionsVisible = !actionsVisible }
                ),
            shape = RoundedCornerShape(18.dp),
            color = HomeCard,
            border = BorderStroke(
                width = 1.dp,
                color = if (isDoneToday) HomeGreen.copy(alpha = 0.4f) else accentColor.copy(alpha = 0.26f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header row: color avatar + title + status / menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val avatarTextTint = if (accentColor.luminance() > 0.55f) HomeObsidian else Color.White
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(accentColor.copy(alpha = 0.22f))
                            .border(1.5.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(13.dp))
                    ) {
                        if (isDoneToday) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Completed today",
                                tint = HomeGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.title.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = avatarTextTint
                                    )
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.description.isNotBlank()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorScheme.onSurface.copy(alpha = 0.68f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (actionsVisible) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    actionsVisible = false
                                    onEditClick()
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit challenge",
                                    tint = HomeGold,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    actionsVisible = false
                                    onDeleteClick()
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete challenge",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isDoneToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HomeGreen.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Done",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = HomeGreen
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            } else if (isScheduledToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HomeGold.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = HomeGold
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Box {
                                IconButton(
                                    onClick = { cardMenuExpanded = true },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "Challenge options",
                                        tint = colorScheme.onSurface.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = cardMenuExpanded,
                                    onDismissRequest = { cardMenuExpanded = false },
                                    modifier = Modifier.background(HomeCard)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit", color = colorScheme.onSurface) },
                                        onClick = {
                                            cardMenuExpanded = false
                                            onEditClick()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = null,
                                                tint = HomeGold
                                            )
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = Color(0xFFEF4444)) },
                                        onClick = {
                                            cardMenuExpanded = false
                                            onDeleteClick()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = Color(0xFFEF4444)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Metadata pills row (readable 12sp typography)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (focusLabel != null) {
                        ChallengeMetaPill(
                            icon = Icons.Outlined.Timer,
                            text = focusLabel
                        )
                    }
                    ChallengeMetaPill(
                        icon = Icons.Outlined.CalendarMonth,
                        text = scheduleLabel
                    )
                    if (reminderLabel != null) {
                        ChallengeMetaPill(
                            icon = Icons.Outlined.Alarm,
                            text = reminderLabel
                        )
                    }
                }

                // Challenge streak progress bar + day count
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (isDoneToday || progressFraction >= 1f) HomeGreen else accentColor,
                        trackColor = colorScheme.onSurface.copy(alpha = 0.1f),
                        strokeCap = StrokeCap.Round
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$completedDays / $totalDays days completed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colorScheme.onSurface.copy(alpha = 0.64f)
                            )
                        )
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDoneToday) HomeGreen else HomeGold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeMetaPill(
    icon: ImageVector,
    text: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = HomeCardSubtle
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HomeGold.copy(alpha = 0.85f),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colorScheme.onSurface.copy(alpha = 0.82f),
                    fontSize = 11.sp
                ),
                maxLines = 1
            )
        }
    }
}
