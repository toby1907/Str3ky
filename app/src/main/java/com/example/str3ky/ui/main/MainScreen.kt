package com.example.str3ky.ui.main

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.core.view.WindowCompat
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import com.example.str3ky.R
import com.example.str3ky.data.Goal
import com.example.str3ky.data.Occurrence
import com.example.str3ky.millisecondsToMinutes
import com.example.str3ky.ui.main.components.EmptyChallengesState
import com.example.str3ky.ui.main.components.OrderSection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.example.str3ky.ui.nav.ACHIEVEMENTS_SCREEN
import com.example.str3ky.ui.nav.PROGRESS_SCREEN
import com.example.str3ky.ui.nav.SETTINGS_SCREEN
import com.example.str3ky.ui.onboarding.HomeSpotlightTour
import com.example.str3ky.ui.onboarding.HomeTourTarget
import com.example.str3ky.ui.onboarding.OnboardingOverlay
import com.example.str3ky.ui.add_challenge_screen.AddScreenViewModel
import com.example.str3ky.ui.add_challenge_screen.InlineAddChallengeSheet
import com.example.str3ky.ui.add_challenge_screen.UiEvent
import com.example.str3ky.use_case.GoalsEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.str3ky.ui.achievements.AchievementViewModel
import com.example.str3ky.ui.achievements.AchievementBanner
import androidx.navigation.NavHostController
import com.example.str3ky.ui.snackbar.ObserveAsEvents
import com.example.str3ky.ui.snackbar.SnackbarController
import com.example.str3ky.ui.snackbar.SnackbarEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    viewModel:MainScreenViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val addViewModel: AddScreenViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()
    var showInlineAddSheet by remember { mutableStateOf(false) }
    var goalPendingDeletion by remember { mutableStateOf<Goal?>(null) }
    val achievementVM: AchievementViewModel = hiltViewModel()
    val unseen by achievementVM.unseenCount.collectAsState()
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    addViewModel.resetDraft()
                    showInlineAddSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.onGloballyPositioned { coords ->
                    recordTourTarget(HomeTourTarget.ADD_FAB, coords.boundsInRoot())
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.add_icon),
                    contentDescription = "Add challenge"
                )
            }
        },
        topBar = {
            TopAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(0.dp),
                title = {
                    Text(
                        text = "Challenges",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                actions = {
                    // Trophy icon with badge
                    IconButton(
                        onClick = { navController.navigate(ACHIEVEMENTS_SCREEN); achievementVM.markAllSeen() },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            recordTourTarget(HomeTourTarget.ACHIEVEMENTS, coords.boundsInRoot())
                        }
                    ) {
                        if (unseen > 0) {
                            BadgedBox(badge = { Badge { Text(text = unseen.toString()) } }) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Achievements"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Achievements"
                            )
                        }
                    }

                    // Sort
                    IconButton(onClick = { viewModel.onEvent(GoalsEvent.ToggleOrderSection) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.sorting_icon),
                            contentDescription = "Sort challenges"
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
                                painter = painterResource(id = R.drawable.more_vert_24px),
                                contentDescription = "More options"
                            )
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            scrollState = menuScrollState,
                        ) {
                            DropdownMenuItem(
                                text = { Text("Achievements") },
                                onClick = {
                                    menuExpanded = false
                                    navController.navigate(ACHIEVEMENTS_SCREEN)
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.arrow_up_circle_icon),
                                        contentDescription = ""
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                onClick = {
                                    menuExpanded = false
                                    navController.navigate(SETTINGS_SCREEN)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        content = { it ->

          Column(
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(it)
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
                            .padding(vertical = 16.dp),
                        noteOrder = state.goalOrder,
                        onOrderChange = {
                            viewModel.onEvent(GoalsEvent.Order(it))
                        }
                    )
                }
                if (state.goals.isEmpty()) {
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
                } else {
                    LazyColumn(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        content = {
                            items(state.goals) { goal ->
                                ChallengListItem(
                                    goal,
                                    navController,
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
                        })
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
            title = { Text("Delete challenge?") },
            text = { Text("This challenge will be removed. You can undo for a short time.") },
            dismissButton = {
                TextButton(onClick = { goalPendingDeletion = null }) {
                    Text("Cancel")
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
                    Text("Delete")
                }
            }
        )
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
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
 Column (verticalArrangement = Arrangement.spacedBy(4.dp),
     horizontalAlignment = Alignment.CenterHorizontally) {
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = when (dismissState.dismissDirection) {
                        SwipeToDismissBoxValue.StartToEnd -> Arrangement.Start
                        SwipeToDismissBoxValue.EndToStart -> Arrangement.End
                        SwipeToDismissBoxValue.Settled, null -> Arrangement.End
                    }
                ) {
                    when (dismissState.dismissDirection) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            Icon(
                                imageVector = Icons.Outlined.Archive,
                                contentDescription = "Archive challenge"
                            )
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            Row {
                                IconButton(onClick = onEditClick) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit challenge"
                                    )
                                }
                                IconButton(onClick = onDeleteClick) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete challenge"
                                    )
                                }
                            }
                        }
                        SwipeToDismissBoxValue.Settled, null -> Unit
                    }
                }
            }
        ) {
        ListItem(
            modifier = Modifier.combinedClickable(
                onClick = {
                    navController.navigate(PROGRESS_SCREEN + "?goalId=${item.id}")
                },
                onLongClick = { actionsVisible = !actionsVisible }
            ),
            headlineContent = {
                Text(
                    text = item.title,
                    color = MaterialTheme.colorScheme.primary
                )

            },
            leadingContent = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        )
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            color = Color.Transparent,
                            shape = CircleShape
                        )

                ) {
                    Text(
                        text = if (item.title.isNotEmpty()) "${item.title[0].uppercaseChar()}" else ""
                    )
                }
            },
            supportingContent = {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (item.focusSet > 0L) {
                                Icon(
                                    painter = painterResource(id = R.drawable.arrow_up_circle_icon),
                                    contentDescription = ""
                                )
                                Text(
                                    text = millisecondsToMinutes(item.focusSet).toString() + " mins",
                                    style = TextStyle(fontSize = 8.sp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.calendar_icon),
                                contentDescription = ""
                            )
                            val text = when (item.occurrence.dayOption.name) {
                                Occurrence.DAILY.name -> "Daily"
                                Occurrence.DAILY_WITHOUT_WEEKEND.name -> ""
                                Occurrence.CUSTOM.name -> "${item.occurrence.selectedDays.size} days weekly"
                                else -> ""
                            }
                            Text(
                                text = text,
                                style = TextStyle(fontSize = 8.sp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (item.alarmTime != null) {
                                Icon(
                                    painter = painterResource(id = R.drawable.alert_icon),
                                    contentDescription = ""
                                )
                                val selectedDate = Date(item.alarmTime)
                                Text(
                                    text = formatter.format(selectedDate),
                                    style = TextStyle(fontSize = 8.sp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    // Show description (if available) under the supporting row
                    val desc = item.description
                    if (desc.isNotBlank()) {
                        Text(
                            text = desc,
                            style = TextStyle(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            ),
            trailingContent = {
                if (actionsVisible) {
                    Row {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit challenge"
                            )
                        }
                        IconButton(onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete challenge"
                            )
                        }
                    }
                }
            }
        )
        }
     HorizontalDivider(color = MaterialTheme.colorScheme.onSurface, thickness = 0.25.dp)
    }
}
