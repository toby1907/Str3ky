@file:Suppress("unused")

package com.toby1907.str3ky

import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.toby1907.str3ky.core.notification.TimerService
import com.toby1907.str3ky.data.CountdownTimerManager
import com.toby1907.str3ky.data.CountdownTimerManager.Phase
import com.toby1907.str3ky.data.TimerState
import com.toby1907.str3ky.repository.GoalRepositoryImpl
import com.toby1907.str3ky.theme.Str3kyTheme
import com.toby1907.str3ky.ui.nav.DONE_SCREEN
import com.toby1907.str3ky.ui.nav.MAIN_SCREEN
import com.toby1907.str3ky.ui.nav.MyAppNavHost
import com.toby1907.str3ky.ui.nav.SESSION_SCREEN
import com.toby1907.str3ky.ui.snackbar.SnackbarController
import com.toby1907.str3ky.ui.snackbar.SnackbarEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

private const val ACTION_EXPAND_FROM_PIP = "com.toby1907.str3ky.ACTION_EXPAND_FROM_PIP"

private val PipObsidian = Color(0xFF15130B)
private val PipGold = Color(0xFFD9C76F)
private val PipGoldSoft = Color(0xFFF3E49D)
private val PipGreen = Color(0xFF6EE7B7)
private val PipText = Color(0xFFF2ECE0)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var goalRepository: GoalRepositoryImpl
    @Inject
    lateinit var countdownTimerManager: CountdownTimerManager

    // Compose-observed flag for PiP mode
    private var isInPip by mutableStateOf(false)

    // Flow for sending PiP intents into Compose (e.g., expand action -> navigate to session)
    private val pipCommand = MutableSharedFlow<Intent>(replay = 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            isInPip = isInPictureInPictureMode
        }

        // Re-register reminders once on activity creation to recover from OEM process kills or updates.
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                goalRepository.rescheduleAllReminders()
            } catch (e: Exception) {
                Log.w("MainActivity", "Failed to reschedule reminders on launch: ${e.message}")
            }
        }

        val shouldRequestNotifications = intent.getBooleanExtra(GoalRepositoryImpl.EXTRA_REQUEST_POST_NOTIFICATIONS, false)

        setContent {
            Str3kyTheme {
                val coroutineScope = rememberCoroutineScope()

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = { isGranted ->
                        if (!isGranted) {
                            coroutineScope.launch {
                                SnackbarController.sendEvent(
                                    SnackbarEvent(
                                        message = "Notifications are off. You can enable them anytime in Settings.",
                                    )
                                )
                            }
                        }
                    }
                )

                LaunchedEffect(shouldRequestNotifications) {
                    if (shouldRequestNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val permission = android.Manifest.permission.POST_NOTIFICATIONS
                        val currentStatus = ContextCompat.checkSelfPermission(applicationContext, permission)
                        if (currentStatus != PackageManager.PERMISSION_GRANTED) {
                            notificationPermissionLauncher.launch(permission)
                        }
                    }
                }

                val navController = rememberNavController()
                val timerState by countdownTimerManager.timerState.collectAsState()
                val currentPhase by countdownTimerManager.currentPhase.collectAsState()
                val isSessionInProgress by countdownTimerManager.isSessionInProgress.collectAsState()

                // Keep PiP params (and API 31+ seamless auto-enter + Play/Pause RemoteAction icon)
                // continuously synced with live timer state so first-entry into PiP never glitches.
                LaunchedEffect(timerState, currentPhase, isSessionInProgress) {
                    syncPipParams(
                        autoEnter = isSessionInProgress && timerState != TimerState.Initial && timerState != TimerState.Finished
                    )
                }

                // Collect PiP commands from activity (e.g. expand action) and react
                LaunchedEffect(Unit) {
                    pipCommand.collectLatest { intentFromPip ->
                        try {
                            val gid = intentFromPip.getIntExtra("goalId", -1)
                            val sess = intentFromPip.getIntExtra("sessionDuration", -1)
                            Log.d("MainActivity", "PiP expand intent received: goalId=$gid sessionDuration=$sess action=${intentFromPip.action}")

                            var managerCompleted = false
                            try {
                                var completionAttempts = 0
                                while (completionAttempts < 10) {
                                    managerCompleted = try {
                                        countdownTimerManager.isCompleted.value || countdownTimerManager.lastFinishedAt.value != 0L || countdownTimerManager.currentPhase.value == Phase.COMPLETED
                                    } catch (_: Throwable) {
                                        false
                                    }
                                    if (managerCompleted) break
                                    delay(100)
                                    completionAttempts++
                                }
                            } catch (_: Throwable) {
                                managerCompleted = false
                            }

                            val sessionRoute = "$SESSION_SCREEN?goalId=${gid}&totalSessions=-1&sessionDuration=${sess}&progressDate=0"
                            val doneRoute = "$DONE_SCREEN?goalId=${gid}&sessionDuration=${sess}&progressDate=0"

                            var attempts = 0
                            while (navController.currentDestination == null && attempts < 50) {
                                delay(20)
                                attempts++
                            }

                            val routeToNavigate = if (managerCompleted) doneRoute else sessionRoute

                            try {
                                val inProgress = countdownTimerManager.sessionInProgress()
                                val isRunning = countdownTimerManager.timerState.value == TimerState.Running
                                Log.d("MainActivity", "Timer manager state: inProgress=$inProgress isRunning=$isRunning managerCompleted=$managerCompleted")
                                if (!managerCompleted && inProgress && !isRunning) {
                                    Log.d("MainActivity", "Resuming countdown after expand")
                                    countdownTimerManager.resumeCountdown { routeToOpen, _ ->
                                        try {
                                            Log.d("MainActivity", "resumeCountdown requested nav to $routeToOpen")
                                            navController.navigate(routeToOpen)
                                        } catch (e: Throwable) {
                                            Log.w("MainActivity", "resumeCountdown navigation failed: ${e.message}")
                                        }
                                    }
                                }
                            } catch (resumeEx: Throwable) {
                                Log.w("MainActivity", "Failed to resume countdown on expand: ${resumeEx.message}")
                            }

                            try {
                                Log.d("MainActivity", "Navigating to route: $routeToNavigate (attempts=$attempts) managerCompleted=$managerCompleted")
                                navController.navigate(routeToNavigate) {
                                    launchSingleTop = true
                                    popUpTo(MAIN_SCREEN) { inclusive = false }
                                    restoreState = true
                                }
                                Log.d("MainActivity", "Navigation requested to $routeToNavigate")
                            } catch (navEx: Throwable) {
                                Log.w("MainActivity", "Navigation to route failed: ${navEx.message}")
                                try {
                                    navController.navigate(routeToNavigate)
                                    Log.d("MainActivity", "Fallback navigation requested to $routeToNavigate")
                                } catch (fallbackEx: Throwable) {
                                    Log.e("MainActivity", "Both navigation attempts failed: ${fallbackEx.message}")
                                }
                            }
                        } catch (e: Throwable) {
                            Log.w("MainActivity", "Error handling PiP expand intent: ${e.message}")
                        }
                    }
                }

                // Keep MyAppNavHost mounted at all times so entering/exiting PiP never destroys
                // navigation or screen composition state (prevents first-entry & expand flicker).
                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            MyAppNavHost(
                                navController = navController,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (isInPip) {
                        val timeLeft by countdownTimerManager.timeLeftInMillisFlow.collectAsState()
                        val target by countdownTimerManager.currentTimeTargetInMillisFlow.collectAsState()
                        val goalState by countdownTimerManager._goalState.collectAsState()
                        val goalTitle = goalState.goal?.title.orEmpty()
                        PiPMiniPlayer(
                            timeLeftMillis = timeLeft,
                            targetMillis = target,
                            phase = currentPhase,
                            isRunning = timerState == TimerState.Running,
                            goalTitle = goalTitle
                        )
                    }
                }
            }
        }
    }

    private fun isPipSupported(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val supportsPip = packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        val am = getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        val isLowRam = am?.isLowRamDevice ?: false
        return supportsPip && !isLowRam
    }

    private fun buildPipParams(autoEnter: Boolean): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null

        val isRunning = countdownTimerManager.timerState.value == TimerState.Running
        val phase = countdownTimerManager.currentPhase.value
        val goalTitle = countdownTimerManager._goalState.value.goal?.title?.takeIf { it.isNotBlank() } ?: "Str3ky Focus"
        val subtitle = when {
            phase == Phase.COMPLETED -> "Session complete"
            phase == Phase.BREAK -> if (isRunning) "Short break" else "Break paused"
            else -> if (isRunning) "Focus ongoing" else "Focus paused"
        }

        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(autoEnter)
            builder.setSeamlessResizeEnabled(true)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            builder.setTitle(goalTitle)
            builder.setSubtitle(subtitle)
        }

        val actions = mutableListOf<RemoteAction>()

        val playPauseIntent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_PIP_TOGGLE_PLAY_PAUSE
        }
        val playPausePending = PendingIntent.getService(
            this,
            1,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val playPauseIconRes = if (isRunning) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        actions.add(
            RemoteAction(
                Icon.createWithResource(this, playPauseIconRes),
                if (isRunning) "Pause" else "Resume",
                if (isRunning) "Pause session" else "Resume session",
                playPausePending
            )
        )

        val stopIntent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_PIP_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        actions.add(
            RemoteAction(
                Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                "Stop",
                "Stop the session",
                stopPendingIntent
            )
        )

        try {
            val expandIntent = Intent(this, MainActivity::class.java).apply {
                action = ACTION_EXPAND_FROM_PIP
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("goalId", countdownTimerManager.goalId.value)
                putExtra("sessionDuration", countdownTimerManager.sessionDuration.value)
            }
            val expandPending = PendingIntent.getActivity(
                this,
                3,
                expandIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            actions.add(
                RemoteAction(
                    Icon.createWithResource(this, android.R.drawable.ic_menu_view),
                    "Open",
                    "Open Str3ky",
                    expandPending
                )
            )
        } catch (t: Throwable) {
            Log.w("MainActivity", "Failed to add PiP expand action: ${t.message}")
        }

        return builder.setActions(actions).build()
    }

    private fun syncPipParams(autoEnter: Boolean) {
        if (!isPipSupported() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        try {
            val params = buildPipParams(autoEnter = autoEnter) ?: return
            setPictureInPictureParams(params)
        } catch (t: Throwable) {
            Log.w("MainActivity", "syncPipParams failed: ${t.message}")
        }
    }

    private fun enterPipMode() {
        if (!isPipSupported() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (isInPictureInPictureMode || isFinishing || isChangingConfigurations) return

        runOnUiThread {
            try {
                // Ensure the TimerService is running so notifications and background updates continue
                try {
                    val refreshIntent = Intent(this, TimerService::class.java).apply {
                        action = TimerService.ACTION_REFRESH_NOTIFICATION
                    }
                    startService(refreshIntent)
                } catch (e: Exception) {
                    Log.w("MainActivity", "Failed to ensure TimerService running before PiP: ${e.message}")
                }

                val params = buildPipParams(autoEnter = true) ?: return@runOnUiThread
                val entered = enterPictureInPictureMode(params)
                if (entered) {
                    isInPip = true
                }
                Log.d("MainActivity", "enterPictureInPictureMode returned: $entered")
            } catch (t: Throwable) {
                Log.w("MainActivity", "enterPipMode failed: ${t.message}")
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // On Android 12+ (API 31+), setAutoEnterEnabled(true) handles PiP transitions seamlessly
        // without double-invoking enterPictureInPictureMode. Only invoke manually on API 26-30.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
        try {
            if (countdownTimerManager.sessionInProgress()) {
                enterPipMode()
            }
        } catch (e: Exception) {
            Log.w("MainActivity", "onUserLeaveHint failed to enter PiP: ${e.message}")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        try {
            val act = intent.action
            if (act == ACTION_EXPAND_FROM_PIP) {
                runOnUiThread {
                    isInPip = false
                }
                try {
                    lifecycleScope.launch {
                        pipCommand.emit(intent)
                    }
                } catch (_: Throwable) {}
            }
        } catch (e: Exception) {
            Log.w("MainActivity", "onNewIntent handling failed: ${e.message}")
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPip = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            // Ensure foreground service notification stays alive while in PiP
            sendRefreshNotificationToService()
        } else {
            // If PiP was dismissed while a session is active, ensure the service posts the
            // correct running / resume notification so the user keeps lock-screen & shade controls.
            try {
                if (countdownTimerManager.sessionInProgress()) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            if (this.hasWindowFocus()) {
                                Log.d("MainActivity", "PiP exit detected: activity in foreground (enlarged).")
                            } else {
                                Log.d("MainActivity", "PiP exit detected: activity not in foreground; refreshing notification.")
                                sendRefreshNotificationToService()
                            }
                        } catch (inner: Exception) {
                            Log.w("MainActivity", "Error during PiP exit follow-up: ${inner.message}")
                            sendRefreshNotificationToService()
                        }
                    }, 300L)
                }
            } catch (e: Exception) {
                Log.w("MainActivity", "Failed to schedule notification refresh on PiP exit: ${e.message}")
            }
        }
    }

    private fun sendRefreshNotificationToService() {
        try {
            val intent = Intent(this, TimerService::class.java).apply {
                action = TimerService.ACTION_REFRESH_NOTIFICATION
            }
            startService(intent)
        } catch (e: Exception) {
            Log.w("MainActivity", "sendRefreshNotificationToService failed: ${e.message}")
        }
    }
}

@Composable
fun PermissionDialog(
    title: String,
    description: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title)
        },
        text = {
            Text(text = description)
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(text = stringResource(id = R.string.ok))
            }
        }
    )
}

@Composable
fun PiPMiniPlayer(
    timeLeftMillis: Long,
    targetMillis: Long,
    phase: Phase,
    isRunning: Boolean = true,
    goalTitle: String = ""
) {
    val safeTimeLeft = timeLeftMillis.coerceAtLeast(0L)
    val seconds = (safeTimeLeft / 1000) % 60
    val minutes = (safeTimeLeft / 1000) / 60
    val progress = if (targetMillis > 0L) {
        (safeTimeLeft.toFloat() / targetMillis.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val accentColor = when (phase) {
        Phase.FOCUS_SESSION -> if (isRunning) PipGold else PipGold.copy(alpha = 0.7f)
        Phase.BREAK -> PipGreen
        Phase.COMPLETED -> PipGreen
    }
    val phaseLabel = when {
        phase == Phase.COMPLETED -> "DONE"
        !isRunning -> "PAUSED"
        phase == Phase.BREAK -> "BREAK"
        else -> "FOCUS"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PipObsidian)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.22f),
                        accentColor.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        val availableWidth = maxWidth
        val timerFontSize = when {
            availableWidth < 160.dp -> 26.sp
            availableWidth < 220.dp -> 32.sp
            else -> 38.sp
        }
        val showSubtitle = maxHeight >= 86.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact top status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = phaseLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = accentColor
                            ),
                            maxLines = 1
                        )
                    }
                }

                if (goalTitle.isNotBlank() && availableWidth >= 170.dp) {
                    Text(
                        text = goalTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = PipText.copy(alpha = 0.72f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            // Crisp tabular countdown
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (phase == Phase.COMPLETED) {
                    Text(
                        text = "Completed!",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PipGreen
                        )
                    )
                } else {
                    Text(
                        text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = timerFontSize,
                            fontWeight = FontWeight.Bold,
                            color = PipText,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    if (showSubtitle && targetMillis > 0L) {
                        val targetMins = (targetMillis / 1000) / 60
                        Text(
                            text = "of ${targetMins}m block",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                color = PipGoldSoft.copy(alpha = 0.75f)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom slim progress bar
            LinearProgressIndicator(
                progress = { if (phase == Phase.COMPLETED) 1f else progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = PipText.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}
