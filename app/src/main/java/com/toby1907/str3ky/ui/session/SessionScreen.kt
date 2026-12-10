package com.toby1907.str3ky.ui.session

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import com.toby1907.str3ky.R
import com.toby1907.str3ky.core.notification.TimerService
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.TimerState
import com.toby1907.str3ky.formatMillisecondsToTimeString
import com.toby1907.str3ky.ui.nav.DONE_SCREEN
import com.toby1907.str3ky.ui.nav.SESSION_SCREEN
import kotlinx.coroutines.flow.collectLatest

private val SessionGold = Color(0xFFD9C76F)
private val SessionGoldSoft = Color(0xFFF3E49D)
private val SessionInk = Color(0xFF15130B)
private val SessionCard = Color(0xFF211F16)
private val SessionDialInner = Color(0xFF1A1810)
private val SessionGreen = Color(0xFF6EE7B7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    nav: NavHostController,
    viewModel: SessionScreenViewModel = hiltViewModel(),
    openAndPopUp: (String, String) -> Unit,
) {

    val timerState by viewModel.timerState.collectAsState()
    val goalTitle = viewModel.goalTitle.value
    val context = LocalContext.current
    val activity = context as? Activity
    val screenBackground: Color = colorScheme.background
    val opaqueBackground = screenBackground.copy(alpha = 1f)

    // Notification permission request (Android 13+)
    val showPermissionDialog = remember { mutableStateOf(false) }
    val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.POST_NOTIFICATIONS else null

    val hasNotificationPermission = if (notificationPermission != null) {
        ContextCompat.checkSelfPermission(context, notificationPermission) == PackageManager.PERMISSION_GRANTED
    } else true

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (!granted) {
                // If user denied and we should NOT show rationale, it means "Don't ask again" -> navigate to in-app help
                val shouldShow = activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, notificationPermission ?: "") } ?: true
                if (!shouldShow) {
                    // navigate to in-app help screen
                    nav.navigate(com.toby1907.str3ky.ui.nav.NOTIFICATIONS_HELP_SCREEN)
                }
            }
            showPermissionDialog.value = false
        }
    )

    LaunchedEffect(key1 = Unit) {
        // Removed automatic start on entering the screen. User must press play to start.
        // Prompt for notification permission once when entering the screen if not granted
        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            showPermissionDialog.value = true
        }

        viewModel.sessionCompleted.collectLatest { completed ->
            if (completed) {
                // Stop the service and navigate to done screen
                val intent = Intent(context, TimerService::class.java)
                context.stopService(intent)
                // Navigate/pop with same deep link args as before
                openAndPopUp(
                    DONE_SCREEN + "?goalId=${viewModel.countdownTimerManager.goalId.value}&sessionDuration=${viewModel.countdownTimerManager._sessionTotalDurationMillis.value}&progressDate=${viewModel.countdownTimerManager.progressDate.value}",
                    SESSION_SCREEN
                )
            }
        }
    }

    // Defensive navigation: when returning from PiP the sessionCompleted flow may not replay.
    // Use the persistent manager state to decide whether we should navigate to DONE_SCREEN.
    val lastFinishedAtState = viewModel.countdownTimerManager.lastFinishedAt.collectAsState(initial = 0L)
    val lastFinishedPhaseState = viewModel.countdownTimerManager.lastFinishedPhase.collectAsState(initial = null)
    val currentPhaseState = viewModel.countdownTimerManager.currentPhase.collectAsState(initial = CountdownTimerManager.Phase.FOCUS_SESSION).value
    // Remember a one-time navigation guard to avoid double navigation (survives simple recompositions, but resets when screen is recreated)
    val navigationHandled = rememberSaveable { mutableStateOf(false) }
    // One-time feedback guard (sound/vibration)
    val feedbackHandled = rememberSaveable { mutableStateOf(false) }
    // Track whether this screen instance was opened as a fresh navigation (user explicitly came here)
    // or as a resume from background/PiP. We treat the first ON_RESUME after onStart as initial entry.
    val isInitialEntry = rememberSaveable { mutableStateOf(true) }

    // Play a one-time sound & vibration when session completion is detected
    @SuppressLint("MissingPermission")
    fun playCompletionFeedback(ctx: Context) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(ctx, uri)
            ringtone?.play()
        } catch (_: Throwable) {}
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                ctx.getSystemService(Vibrator::class.java)
            } else null
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(200)
                }
            }
        } catch (_: Throwable) {}
    }

    // Observe lifecycle resume (covers expanding from PiP). When resumed, check manager state and navigate if needed.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val lastFinishedAt = lastFinishedAtState.value
                val lastFinishedPhase = lastFinishedPhaseState.value
                val finishedByManager = lastFinishedAt != 0L && lastFinishedPhase != null
                val finishedByPhase = currentPhaseState == CountdownTimerManager.Phase.COMPLETED
                val managerCompletedNow = viewModel.countdownTimerManager.isCompleted.value

                // Log state for debugging
                Log.d(
                    "SessionScreen",
                    "onResume: isInitialEntry=${isInitialEntry.value} managerCompleted=$managerCompletedNow finishedByManager=$finishedByManager finishedByPhase=$finishedByPhase navigationHandled=${navigationHandled.value}"
                )

                if (isInitialEntry.value) {
                    // Mark that we've handled the initial resume for this screen instance.
                    // If this is a PiP/notification resume (service already running & session completed),
                    // we still want to redirect to DONE_SCREEN. For a genuine fresh navigation to this
                    // screen after completion (user wants another session), timerState should be Initial
                    // and managerCompletedNow/finished flags should be false.
                    isInitialEntry.value = false

                    // If this very first resume already reports a completed session, treat it as a
                    // PiP/background resume and redirect to DONE_SCREEN. This avoids the case where
                    // expanding PiP shows a stale Session screen.
                    if (!navigationHandled.value && (managerCompletedNow || finishedByManager || finishedByPhase)) {
                        try {
                            context.stopService(Intent(context, TimerService::class.java))
                        } catch (_: Throwable) {}
                        openAndPopUp(
                            DONE_SCREEN + "?goalId=${viewModel.countdownTimerManager.goalId.value}&sessionDuration=${viewModel.countdownTimerManager._sessionTotalDurationMillis.value}&progressDate=${viewModel.countdownTimerManager.progressDate.value}",
                            SESSION_SCREEN
                        )
                        navigationHandled.value = true
                    }
                } else {
                    // Subsequent resumes: if the manager reports completion and we haven't
                    // navigated yet, redirect to DONE_SCREEN. This covers later PiP expands
                    // or returning from background while the same screen instance is alive.
                    if (!navigationHandled.value && (managerCompletedNow || finishedByManager || finishedByPhase)) {
                        try {
                            context.stopService(Intent(context, TimerService::class.java))
                        } catch (_: Throwable) {}
                        openAndPopUp(
                            DONE_SCREEN + "?goalId=${viewModel.countdownTimerManager.goalId.value}&sessionDuration=${viewModel.countdownTimerManager._sessionTotalDurationMillis.value}&progressDate=${viewModel.countdownTimerManager.progressDate.value}",
                            SESSION_SCREEN
                        )
                        navigationHandled.value = true
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // When lastFinishedAt/lastFinishedPhase change, only play feedback and log — navigation is handled on lifecycle resume
    LaunchedEffect(lastFinishedAtState.value, lastFinishedPhaseState.value) {
        val lastFinishedAt = lastFinishedAtState.value
        val lastFinishedPhase = lastFinishedPhaseState.value
        Log.d("SessionScreen", "LaunchedEffect (no-nav): currentPhase=$currentPhaseState lastFinishedAt=$lastFinishedAt lastFinishedPhase=$lastFinishedPhase navigationHandled=${navigationHandled.value}")
        val finishedByManager = lastFinishedAt != 0L && lastFinishedPhase != null
        val managerCompletedNow = viewModel.countdownTimerManager.isCompleted.value
        val finishedConfirmed = managerCompletedNow || finishedByManager || currentPhaseState == CountdownTimerManager.Phase.COMPLETED
        if (finishedConfirmed && !feedbackHandled.value) {
            playCompletionFeedback(context)
            feedbackHandled.value = true
        }
    }

    if (showPermissionDialog.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog.value = false },
            containerColor = SessionCard,
            title = {
                Text(
                    text = context.getString(R.string.notifications_permission_title),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = context.getString(R.string.notifications_permission_message),
                    color = colorScheme.onSurface.copy(alpha = 0.78f)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    notificationPermission?.let { permissionLauncher.launch(it) }
                }) {
                    Text(
                        text = context.getString(R.string.allow),
                        color = SessionGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog.value = false }) {
                    Text(
                        text = context.getString(R.string.later),
                        color = colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = screenBackground,
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .background(opaqueBackground)
                    .statusBarsPadding(),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = goalTitle.ifBlank { "Focus Session" },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (goalTitle.isNotBlank()) {
                            Text(
                                text = "Focus Session",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SessionGoldSoft.copy(alpha = 0.75f)
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = opaqueBackground,
                    actionIconContentColor = colorScheme.onSurface,
                    titleContentColor = colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = { nav.navigateUp() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back_icon),
                            contentDescription = "Back",
                            tint = colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBackground)
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Timer(
                modifier = Modifier.fillMaxSize(),
                viewModel = viewModel,
                openAndPopUp = openAndPopUp,
                timerState = timerState
            )
        }
    }
}

@Composable
private fun Timer(
    modifier: Modifier = Modifier,
    viewModel: SessionScreenViewModel,
    openAndPopUp: (String, String) -> Unit,
    timerState: TimerState
) {
    val currentPhaseEnum = viewModel.countdownTimerManager.currentPhase.collectAsState().value
    // Determine completion from manager fields. Split checks so we don't include `currentPhaseEnum` in the
    // `isFinishedByManager` flag (that would make the effectivePhaseEnum branch tautological).
    val lastFinishedAt = viewModel.countdownTimerManager.lastFinishedAt.collectAsState(initial = 0L).value
    val lastFinishedPhase = viewModel.countdownTimerManager.lastFinishedPhase.collectAsState(initial = null).value
    val managerCompleted = viewModel.countdownTimerManager.isCompleted.value
    // finishedByManager = explicit timestamp/phase recorded by manager/service
    val finishedByManager = lastFinishedAt != 0L && lastFinishedPhase != null
    // For UI purposes, consider session finished if managerCompleted OR finishedByManager OR the current phase is COMPLETED
    val isFinishedConfirmed = managerCompleted || finishedByManager || (currentPhaseEnum == CountdownTimerManager.Phase.COMPLETED)

    // effectivePhaseEnum: if the manager reports the phase is COMPLETED but the manager hasn't yet recorded
    // finished timestamp/flag, treat it as FOCUS_SESSION to avoid showing completed prematurely.
    val effectivePhaseEnum = if (currentPhaseEnum == CountdownTimerManager.Phase.COMPLETED) {
        if (managerCompleted || finishedByManager) CountdownTimerManager.Phase.COMPLETED else CountdownTimerManager.Phase.FOCUS_SESSION
    } else currentPhaseEnum

    val focusSet = viewModel.countdownTimerManager.focusSet.collectAsState(initial = 0)
    // Collect totalFocusSet first so we can use it in computedInitialSessions without calling .value on flows directly
    val totalFocusSetState = viewModel.countdownTimerManager.totalFocusSet.collectAsState(initial = viewModel.initialTotalSessions)
    val managerTotalSessions = totalFocusSetState.value
    val computedInitialSessions = maxOf(viewModel.initialTotalSessions, managerTotalSessions)

    val totalFocusSet = totalFocusSetState
    // Initialize breakSet using the already-collected public focusSet state instead of accessing a private flow
    val breakSet = viewModel.countdownTimerManager.breakSet.collectAsState(initial = focusSet.value)
    // Derive the displayed total breaks directly from the total sessions (totalSessions - 1)
    val displayedTotalBreaks = if (totalFocusSet.value > 1) totalFocusSet.value - 1 else 0

    // Log the computed seeds once at composition to help debug transient UI seeds
    LaunchedEffect(key1 = computedInitialSessions) {
        Log.d("SessionScreen", "computedInitialSessions=$computedInitialSessions displayedTotalBreaks=${if (computedInitialSessions > 1) computedInitialSessions - 1 else 0} managerTotalSessions=$managerTotalSessions saved=${viewModel.initialTotalSessions}")
    }

    // Use timerState as the primary source of truth for whether a session/break is active to
    // avoid a small race where the manager's isSessionInProgress flow may update slightly later.
    val isActiveByTimerState = timerState is TimerState.Running || timerState is TimerState.Paused
    val isRunning = timerState is TimerState.Running
    val isPaused = timerState is TimerState.Paused

    // Compute displayed current index: if the phase is active (by timerState) treat it as current (completed+1)
    val currentFocusIndex = if (effectivePhaseEnum == CountdownTimerManager.Phase.FOCUS_SESSION && isActiveByTimerState) {
        (focusSet.value + 1).coerceAtMost(totalFocusSet.value.coerceAtLeast(1))
    } else {
        focusSet.value.coerceAtLeast(if (totalFocusSet.value > 0 && !isFinishedConfirmed) 1 else 0)
    }

    val currentBreakIndex = if (effectivePhaseEnum == CountdownTimerManager.Phase.BREAK && isActiveByTimerState) {
        (breakSet.value + 1).coerceAtMost(displayedTotalBreaks.coerceAtLeast(1))
    } else {
        breakSet.value
    }

    val isBreakPhase = effectivePhaseEnum == CountdownTimerManager.Phase.BREAK
    val targetAccent = when {
        isFinishedConfirmed -> SessionGreen
        isBreakPhase -> SessionGreen
        else -> SessionGold
    }
    val phaseAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(400),
        label = "session_phase_accent"
    )

    val phaseBadgeText = when (effectivePhaseEnum) {
        CountdownTimerManager.Phase.FOCUS_SESSION -> "FOCUS $currentFocusIndex OF ${totalFocusSet.value.coerceAtLeast(1)}"
        CountdownTimerManager.Phase.BREAK -> "SHORT BREAK $currentBreakIndex OF ${displayedTotalBreaks.coerceAtLeast(1)}"
        CountdownTimerManager.Phase.COMPLETED -> "SESSION COMPLETE"
    }

    val dialSubtitle = when {
        isFinishedConfirmed -> "Great work!"
        isRunning && isBreakPhase -> "Breathe & recharge"
        isRunning -> "Stay locked in"
        isPaused -> "Paused"
        else -> "Tap Play to begin"
    }

    val targetMillis = viewModel.countdownTimerManager.currentTimeTargetInMillis.collectAsState(initial = 0L).value
    val timeLeft = viewModel.countdownTimerManager.timeLeftInMillis.collectAsState(initial = 0L).value
    val progress = if (targetMillis > 0L) (timeLeft.toFloat() / targetMillis.toFloat()).coerceIn(0f, 1f) else 0f
    val formattedTime = formatMillisecondsToTimeString(timeLeft)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Phase badge + multi-block progress stepper
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = phaseAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, phaseAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isFinishedConfirmed -> Icons.Rounded.CheckCircle
                            isBreakPhase -> Icons.Outlined.Coffee
                            else -> Icons.Filled.LocalFireDepartment
                        },
                        contentDescription = null,
                        tint = phaseAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = phaseBadgeText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            color = phaseAccent
                        )
                    )
                }
            }

            val totalBlocks = totalFocusSet.value.coerceIn(1, 10)
            if (totalBlocks > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalBlocks) { index ->
                        val isBlockDone = index < focusSet.value || isFinishedConfirmed
                        val isCurrentBlock = !isFinishedConfirmed &&
                            effectivePhaseEnum == CountdownTimerManager.Phase.FOCUS_SESSION &&
                            index == focusSet.value
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (isCurrentBlock) 26.dp else 14.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isBlockDone -> SessionGreen
                                        isCurrentBlock -> SessionGold
                                        else -> colorScheme.onSurface.copy(alpha = 0.18f)
                                    }
                                )
                        )
                    }
                }
            }
        }

        // Centerpiece glowing countdown dial
        Box(
            modifier = Modifier
                .size(276.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            phaseAccent.copy(alpha = if (isRunning) 0.24f else 0.12f),
                            phaseAccent.copy(alpha = if (isRunning) 0.06f else 0.02f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle inner dial face
            Box(
                modifier = Modifier
                    .size(226.dp)
                    .clip(CircleShape)
                    .background(SessionDialInner)
                    .border(1.dp, colorScheme.onSurface.copy(alpha = 0.06f), CircleShape)
            )

            // Track ring
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier
                    .size(248.dp)
                    .scale(scaleX = -1f, scaleY = 1f),
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round,
                color = phaseAccent.copy(alpha = 0.16f)
            )

            // Active countdown ring
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .size(248.dp)
                    .scale(scaleX = -1f, scaleY = 1f),
                strokeWidth = 14.dp,
                strokeCap = StrokeCap.Round,
                color = phaseAccent
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                if (isFinishedConfirmed) {
                    Text(
                        text = "Session completed!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SessionGreen
                        ),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = formattedTime,
                        style = TextStyle(
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                Text(
                    text = dialSubtitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (isRunning) phaseAccent else colorScheme.onSurface.copy(alpha = 0.62f),
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Control dock + bottom status strip
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TimerButton(
                viewModel = viewModel,
                openAndPopUp = openAndPopUp,
                timerRunning = isRunning,
                accentColor = phaseAccent
            )

            val footerNote = when {
                isFinishedConfirmed -> "Finishing up your session..."
                isBreakPhase -> "Short breather — next focus block starts automatically"
                displayedTotalBreaks > 0 -> "${totalFocusSet.value} focus blocks • $displayedTotalBreaks short ${if (displayedTotalBreaks == 1) "break" else "breaks"}"
                else -> "Single uninterrupted focus session"
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SessionCard,
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Text(
                    text = footerNote,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = colorScheme.onSurface.copy(alpha = 0.72f)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun TimerStartStopButton(
    timerRunning: Boolean,
    accentColor: Color,
    viewModel: SessionScreenViewModel,
    openAndPopUp: (String, String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            onClick = { viewModel.pauseResumeCountdown(openAndPopUp) },
            modifier = Modifier.size(76.dp),
            shape = CircleShape,
            color = accentColor,
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = if (timerRunning) {
                        painterResource(id = R.drawable.pause_24)
                    } else {
                        painterResource(id = R.drawable.play_arrow_fill1_wght400_grad0_opsz24)
                    },
                    contentDescription = if (timerRunning) "Pause session" else "Start session",
                    tint = SessionInk,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Text(
            text = if (timerRunning) "Pause" else "Start",
            style = MaterialTheme.typography.labelSmall.copy(
                color = colorScheme.onSurface.copy(alpha = 0.8f),
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun TimerRestartButton(viewModel: SessionScreenViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            onClick = { viewModel.cancelCountdown() },
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = SessionCard,
            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.16f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.refresh_icon),
                    contentDescription = "Reset session",
                    tint = colorScheme.onSurface.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = "Reset",
            style = MaterialTheme.typography.labelSmall.copy(
                color = colorScheme.onSurface.copy(alpha = 0.65f),
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun TimerButton(
    viewModel: SessionScreenViewModel,
    openAndPopUp: (String, String) -> Unit,
    timerRunning: Boolean,
    accentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        TimerStartStopButton(
            timerRunning = timerRunning,
            accentColor = accentColor,
            viewModel = viewModel,
            openAndPopUp = openAndPopUp
        )
        TimerRestartButton(viewModel = viewModel)
    }
}
