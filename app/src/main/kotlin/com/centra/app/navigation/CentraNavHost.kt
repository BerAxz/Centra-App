package com.centra.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.centra.app.feature.agenda.AgendaScreen
import com.centra.app.feature.agenda.CategoryRoute
import com.centra.app.feature.agenda.EventFormRoute
import com.centra.app.feature.agenda.HabitFormRoute
import com.centra.app.feature.focus.FocusRoute
import com.centra.app.feature.pomodoro.PomodoroScreen
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun CentraNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                CentraDestination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CentraDestination.Agenda.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CentraDestination.Agenda.route) { AgendaScreen(navController) }
            composable(CentraDestination.Pomodoro.route) { PomodoroScreen() }
            composable(CentraDestination.Focus.route) { FocusRoute() }
            composable(CentraRoutes.CATEGORIES) { CategoryRoute() }

            composable(
                "${CentraRoutes.HABIT_FORM}?${CentraRoutes.ARG_HABIT_ID}={${CentraRoutes.ARG_HABIT_ID}}&${CentraRoutes.ARG_DAY}={${CentraRoutes.ARG_DAY}}&${CentraRoutes.ARG_TIME}={${CentraRoutes.ARG_TIME}}",
                arguments = listOf(
                    navArgument(CentraRoutes.ARG_HABIT_ID) { type = NavType.LongType; defaultValue = -1L },
                    navArgument(CentraRoutes.ARG_DAY) { type = NavType.StringType; defaultValue = "" },
                    navArgument(CentraRoutes.ARG_TIME) { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val hId = entry.arguments?.getLong(CentraRoutes.ARG_HABIT_ID)?.takeIf { it > 0 }
                val dayName = entry.arguments?.getString(CentraRoutes.ARG_DAY) ?: ""
                val timeStr = entry.arguments?.getString(CentraRoutes.ARG_TIME) ?: ""
                HabitFormRoute(
                    habitId = hId,
                    prefillDay = DayOfWeek.entries.find { it.name == dayName },
                    prefillTime = try { LocalTime.parse(timeStr) } catch (_: Exception) { null },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                "${CentraRoutes.EVENT_FORM}?${CentraRoutes.ARG_EVENT_ID}={${CentraRoutes.ARG_EVENT_ID}}&${CentraRoutes.ARG_DAY}={${CentraRoutes.ARG_DAY}}&${CentraRoutes.ARG_TIME}={${CentraRoutes.ARG_TIME}}",
                arguments = listOf(
                    navArgument(CentraRoutes.ARG_EVENT_ID) { type = NavType.LongType; defaultValue = -1L },
                    navArgument(CentraRoutes.ARG_DAY) { type = NavType.StringType; defaultValue = "" },
                    navArgument(CentraRoutes.ARG_TIME) { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val eId = entry.arguments?.getLong(CentraRoutes.ARG_EVENT_ID)?.takeIf { it > 0 }
                val dayName = entry.arguments?.getString(CentraRoutes.ARG_DAY) ?: ""
                val timeStr = entry.arguments?.getString(CentraRoutes.ARG_TIME) ?: ""
                EventFormRoute(
                    eventId = eId,
                    prefillDay = DayOfWeek.entries.find { it.name == dayName },
                    prefillTime = try { LocalTime.parse(timeStr) } catch (_: Exception) { null },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}