package com.toby1907.str3ky.ui.nav

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.toby1907.str3ky.ui.achievements.AchievementScreen
import com.toby1907.str3ky.ui.add_challenge_screen.AddChallengeScreen
import com.toby1907.str3ky.ui.add_challenge_screen.AddScreenViewModel
import com.toby1907.str3ky.ui.done.CompletedScreen
import com.toby1907.str3ky.ui.main.HomeScreen
import com.toby1907.str3ky.ui.notifications.NotificationHelpScreen
import com.toby1907.str3ky.ui.progress.ProgressScreen
import com.toby1907.str3ky.ui.session.SessionScreen
import com.toby1907.str3ky.ui.session.SessionSettingsScreen
import com.toby1907.str3ky.ui.settings.SettingsScreen


const val MY_URI = "str3ky://donescreen?goalId={goalId}&sessionDuration={sessionDuration}&progressDate={progressDate}"
const val MY_URI_SESSION_SCREEN = "str3ky://sessionscreen?goalId={goalId}&totalSessions={totalSessions}&sessionDuration={sessionDuration}&progressDate={progressDate}"
const val MY_URI_PROGRESS_SCREEN = "str3ky://progressscreen?goalId={goalId}&progressDate={progressDate}"
const val MY_URI_ACHIEVEMENTS_SCREEN = "str3ky://achievements_screen"
const val MY_ARG = "sessionCompleted"
@Composable
fun rememberAppNavState(
    navController: NavHostController = rememberNavController(),

    ) = remember(navController) {
    AppNavState(
        navController
    )
}
@Composable
fun MyAppNavHost(
    modifier: Modifier = Modifier,
    startDestination: String = "main",
    viewModel: AddScreenViewModel = hiltViewModel(),
    navController: NavHostController

) {
    val snackbarHostState = remember { SnackbarHostState() }



    val appState = remember(navController) { AppNavState(navController) }

    NavHost(
        modifier = modifier,
        navController = appState.navController,
        startDestination = startDestination
    ) {

        composable(MAIN_SCREEN) {
            HomeScreen(
                navController = appState.navController,
                snackbarHostState = snackbarHostState
            )
        }
        composable(
            route ="$ADD_CHALLENGE_SCREEN?goalId={goalId}&goalColor={goalColor}",
            arguments = listOf(
                navArgument(
                    name = "goalId"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "goalColor"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
            )
        ) { entry ->
            val color = entry.arguments?.getInt("goalColor") ?: -1

            AddChallengeScreen(
                onNavigateToAddVoice = {
                    appState.navigate(ADD_CHALLENGE_SCREEN)
                },
                navController = appState.navController,
                snackbarHostState = snackbarHostState,
                noteColor = color
            ) { route, popUp -> appState.navigateAndPopUp(route, popUp) }
        }
        composable(route = "$PROGRESS_SCREEN?goalId={goalId}&progressDate={progressDate}",
            arguments = listOf(
                navArgument(
                    name = "goalId"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                }, navArgument(
                        name = "progressDate"
                        ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                ),
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = MY_URI_PROGRESS_SCREEN
                }
            )
            ){
           ProgressScreen(nav = appState.navController)
        }
        composable(route="$SESSION_SETTINGS_SCREEN?goalId={goalId}&focusTime={focusTime}&progressDate={progressDate}",
            arguments = listOf(
                navArgument(
                    name = "goalId"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "focusTime"
                ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                navArgument(
                    name = "progressDate"
                ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },

                )
            ,
            ){
            SessionSettingsScreen(nav =appState.navController)
        }
        composable(route = "$SESSION_SCREEN?goalId={goalId}&totalSessions={totalSessions}&sessionDuration={sessionDuration}&progressDate={progressDate}",
            arguments = listOf(
                navArgument(
                    name = "goalId"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "totalSessions"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "sessionDuration"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "progressDate"
                ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = MY_URI_SESSION_SCREEN
                }
            )

            ){
            SessionScreen(
                nav = appState.navController,
                openAndPopUp = { route, popUp -> appState.navigateAndPopUp(route, popUp) }
                )
        }
        composable(route ="$DONE_SCREEN?goalId={goalId}&sessionDuration={sessionDuration}&progressDate={progressDate}",
            arguments = listOf(
                navArgument(
                    name = "goalId"
                ) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(
                    name = "sessionDuration"
                ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                navArgument(
                    name = "progressDate"
                ) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                ),
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = MY_URI
                }
            )

            ){entry ->
            val sessionDuration = entry.arguments?.getLong("sessionDuration") ?: 0L
            CompletedScreen(sessionDuration = sessionDuration, nav = appState.navController)
        }
        composable(
            route = ACHIEVEMENTS_SCREEN,
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = MY_URI_ACHIEVEMENTS_SCREEN
                }
            )
        ) {
            AchievementScreen(navController = appState.navController)
        }

        composable(route = NOTIFICATIONS_HELP_SCREEN) {
            NotificationHelpScreen(nav = appState.navController)
        }

        composable(route = SETTINGS_SCREEN) {
            SettingsScreen(nav = appState.navController)
        }
    }

}
