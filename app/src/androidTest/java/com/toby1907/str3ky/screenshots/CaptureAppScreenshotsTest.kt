package com.toby1907.str3ky.screenshots

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.toby1907.str3ky.MainActivity
import com.toby1907.str3ky.data.DayProgress
import com.toby1907.str3ky.data.Duration
import com.toby1907.str3ky.data.Goal
import com.toby1907.str3ky.data.GoalDatabase
import com.toby1907.str3ky.data.Occurrence
import com.toby1907.str3ky.data.OccurrenceSelection
import com.toby1907.str3ky.data.User
import com.toby1907.str3ky.di.AppModule
import com.toby1907.str3ky.repository.SettingsRepository
import com.toby1907.str3ky.toStartOfDayMillis
import com.toby1907.str3ky.ui.achievements.Achievements
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Automated end-to-end screenshot capture test intended to run on an Android emulator
 * (e.g., via GitHub Actions with KVM) to generate fresh, authentic screenshots for
 * `screenshots/` and Play Store listings.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class CaptureAppScreenshotsTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var device: UiDevice
    private lateinit var localScreenshotDir: File
    private val remoteScreenshotDir = "/data/local/tmp/str3ky-screenshots"
    private var primaryGoalId: Int = -1
    private var completedTodayGoalId: Int = -1
    private var todayStartMillis: Long = 0L

    @Before
    fun setUp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val appContext = instrumentation.targetContext.applicationContext
        device = UiDevice.getInstance(instrumentation)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            device.executeShellCommand(
                "pm grant ${appContext.packageName} android.permission.POST_NOTIFICATIONS"
            )
        }

        val dir = File(appContext.getExternalFilesDir(null), "screenshots")
        if (dir.exists()) {
            dir.listFiles()?.forEach { it.delete() }
        } else {
            dir.mkdirs()
        }
        localScreenshotDir = dir

        device.executeShellCommand("mkdir -p $remoteScreenshotDir")

        val db = GoalDatabase.getInstance(appContext)
        val settings = SettingsRepository(AppModule.provideDataStore(appContext))

        todayStartMillis = System.currentTimeMillis().toStartOfDayMillis()

        runBlocking {
            // Skip onboarding & spotlight overlays so main app screens are captured cleanly
            settings.setOnboardingCompleted(true)
            settings.setHomeTourCompleted(true)

            db.clearAllTables()

            val demoUser = User(
                totalHoursSpent = 18.5,
                achievementsUnlocked = listOf(
                    Achievements.BEGINNER_STREAK.copy(isUnlocked = true, isSeen = true),
                    Achievements.NOVICE_STREAK.copy(isUnlocked = true, isSeen = true),
                    Achievements.TIME_TRAVELER.copy(isUnlocked = true, isSeen = true)
                ),
                longestStreak = 14,
                currentStreak = 7,
                lastCompletedDate = todayStartMillis
            )
            val userId = db.userDao().insertUser(demoUser).toInt()

            val morningReminder = reminderMillisFor(hour = 8, minute = 0)
            val eveningReminder = reminderMillisFor(hour = 21, minute = 0)

            val deepWorkProgress = buildDemoProgress(
                todayStart = todayStartMillis,
                totalDays = 30,
                daysElapsedBeforeToday = 11,
                completedIndices = setOf(0, 1, 2, 3, 5, 6, 7, 8, 9, 10),
                includeTodayCompleted = false,
                hoursPerDay = 0.75
            )
            val readingProgress = buildDemoProgress(
                todayStart = todayStartMillis,
                totalDays = 21,
                daysElapsedBeforeToday = 8,
                completedIndices = setOf(0, 1, 2, 3, 4, 5, 6, 7),
                includeTodayCompleted = true,
                hoursPerDay = 0.5
            )
            val strengthProgress = buildDemoProgress(
                todayStart = todayStartMillis,
                totalDays = 30,
                daysElapsedBeforeToday = 7,
                completedIndices = setOf(0, 1, 3, 4, 5, 6),
                includeTodayCompleted = false,
                hoursPerDay = 1.0
            )

            primaryGoalId = db.goalDao().insert(
                Goal(
                    title = "Morning Deep Work",
                    description = "Distraction-free coding before checking messages",
                    durationInfo = Duration(isCompleted = false, countdownTime = 45.0),
                    occurrence = OccurrenceSelection(
                        dayOption = Occurrence.DAILY,
                        selectedDays = emptySet()
                    ),
                    alarmTime = morningReminder,
                    startDate = deepWorkProgress.first().date,
                    progress = deepWorkProgress,
                    color = Color(0xFFD9C76F).toArgb(),
                    completed = false,
                    focusSet = 45L * 60_000L,
                    noOfDays = 30,
                    userId = userId
                )
            ).toInt()

            completedTodayGoalId = db.goalDao().insert(
                Goal(
                    title = "Evening Reading",
                    description = "Read 20 pages before winding down",
                    durationInfo = Duration(isCompleted = false, countdownTime = 30.0),
                    occurrence = OccurrenceSelection(
                        dayOption = Occurrence.DAILY,
                        selectedDays = emptySet()
                    ),
                    alarmTime = eveningReminder,
                    startDate = readingProgress.first().date,
                    progress = readingProgress,
                    color = Color(0xFF10B981).toArgb(),
                    completed = false,
                    focusSet = 30L * 60_000L,
                    noOfDays = 21,
                    userId = userId
                )
            ).toInt()

            db.goalDao().insert(
                Goal(
                    title = "Strength Training",
                    description = "Consistent mobility and resistance session",
                    durationInfo = Duration(isCompleted = false, countdownTime = 60.0),
                    occurrence = OccurrenceSelection(
                        dayOption = Occurrence.DAILY_WITHOUT_WEEKEND,
                        selectedDays = emptySet()
                    ),
                    alarmTime = null,
                    startDate = strengthProgress.first().date,
                    progress = strengthProgress,
                    color = Color(0xFFF59E0B).toArgb(),
                    completed = false,
                    focusSet = 60L * 60_000L,
                    noOfDays = 30,
                    userId = userId
                )
            )
        }
    }

    @Test
    fun captureAllMainScreens() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext

        // 1. Home -> Add Challenge Sheet -> Daily Progress -> Focus Setup -> Focus Session
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Morning Deep Work")
            snap("home")

            // 2. Add Challenge Bottom Sheet
            composeRule.onNodeWithContentDescription("Add challenge").performClick()
            waitForText("New Challenge")
            snap("add_challenge")
            composeRule.onNodeWithContentDescription("Close").performClick()
            waitForText("Morning Deep Work")

            // 3. Daily Progress Screen
            composeRule.onNodeWithText("Morning Deep Work").performClick()
            waitForText("Daily Progress")
            waitForText("Start Today's Session")
            snap("progress")

            // 4. Focus Session Settings Screen
            composeRule.onNodeWithText("Start Today's Session").performClick()
            waitForText("Focus Setup")
            waitForText("Start Focus Session")
            snap("setting")

            // 5. Focus Session Screen
            composeRule.onNodeWithText("Start Focus Session").performClick()
            waitForText("Tap Play to begin")
            snap("focus_session")
        }

        // 6. Success Completion Screen (deep-linked to completed-today challenge)
        val doneIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("str3ky://donescreen?goalId=$completedTodayGoalId&sessionDuration=1800000&progressDate=$todayStartMillis"),
            appContext,
            MainActivity::class.java
        )
        ActivityScenario.launch<MainActivity>(doneIntent).use {
            waitForText("Continue")
            // Let hero ring & SpokenRevealText typewriter finish completely
            SystemClock.sleep(2_800)
            snap("completion_screen")
        }

        // 7. Trophy Cabinet / Achievements Screen
        val achievementsIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("str3ky://achievements_screen"),
            appContext,
            MainActivity::class.java
        )
        ActivityScenario.launch<MainActivity>(achievementsIntent).use {
            waitForText("Achievements")
            SystemClock.sleep(900)
            snap("achievements")
        }
    }

    private fun waitForText(text: String, timeoutMillis: Long = 15_000L) {
        dismissSystemErrorDialogs()
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithText(text, substring = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        device.waitForIdle(2_000)
        SystemClock.sleep(700)
    }

    private fun dismissSystemErrorDialogs() {
        val closeButton = device.findObject(By.text("Close app"))
            ?: device.findObject(By.text("Wait"))
        if (closeButton != null) {
            closeButton.click()
            device.waitForIdle(1_500)
            SystemClock.sleep(400)
        }
    }

    private fun snap(name: String) {
        dismissSystemErrorDialogs()
        val localFile = File(localScreenshotDir, "$name.png")
        val ok = device.takeScreenshot(localFile)
        assertTrue("Failed to capture screenshot: ${localFile.absolutePath}", ok && localFile.exists())

        val remotePath = "$remoteScreenshotDir/$name.png"
        device.executeShellCommand("cp ${localFile.absolutePath} $remotePath")
        val check = device.executeShellCommand("ls $remotePath").trim()
        assertTrue("Failed to copy screenshot to $remotePath (ls: $check)", check.contains("$name.png"))
    }

    private fun reminderMillisFor(hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun buildDemoProgress(
        todayStart: Long,
        totalDays: Int,
        daysElapsedBeforeToday: Int,
        completedIndices: Set<Int>,
        includeTodayCompleted: Boolean,
        hoursPerDay: Double
    ): List<DayProgress> {
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val startMillis = todayStart - daysElapsedBeforeToday * oneDayMs
        return List(totalDays) { index ->
            val dayMillis = startMillis + index * oneDayMs
            val isToday = index == daysElapsedBeforeToday
            val completed = if (isToday) includeTodayCompleted else index in completedIndices
            DayProgress(
                date = dayMillis,
                completed = completed,
                hoursSpent = if (completed) hoursPerDay else 0.0
            )
        }
    }
}
