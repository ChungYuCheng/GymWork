package com.gymwork.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.ui.exercise.ExerciseDetailScreen
import com.gymwork.app.ui.exercise.ExerciseEditScreen
import com.gymwork.app.ui.history.HistoryScreen
import com.gymwork.app.ui.plan.PlanScreen
import com.gymwork.app.ui.session.SessionScreen
import com.gymwork.app.ui.today.ComboScreen
import com.gymwork.app.ui.today.TodayScreen

object Routes {
    const val TODAY = "today"
    const val HISTORY = "history"
    const val PLAN = "plan"
    fun combo(dayId: Long) = "combo/$dayId"
    fun session(dayId: Long, sessionId: Long? = null) = "session/$dayId?sessionId=${sessionId ?: -1}"
    fun exercise(id: Long) = "exercise/$id"
    fun exerciseEdit(id: Long, addToDay: Long? = null) = "exerciseEdit/$id?addToDay=${addToDay ?: -1}"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.TODAY, "首頁", Icons.Filled.FitnessCenter),
    Tab(Routes.HISTORY, "紀錄", Icons.Filled.History),
    Tab(Routes.PLAN, "菜單", Icons.Filled.EditNote),
)

@Composable
fun GymNavHost(repo: WorkoutRepository) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBar) NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Routes.TODAY, modifier = Modifier.padding(bottom = if (showBar) pad.calculateBottomPadding() else androidx.compose.ui.unit.Dp(0f))) {
            composable(Routes.TODAY) {
                TodayScreen(repo = repo, onOpenCombo = { dayId -> nav.navigate(Routes.combo(dayId)) })
            }
            composable("combo/{dayId}", arguments = listOf(navArgument("dayId") { type = NavType.LongType })) { e ->
                ComboScreen(
                    repo = repo, dayId = e.arguments!!.getLong("dayId"),
                    onBack = { nav.popBackStack() },
                    onStart = { dayId -> nav.navigate(Routes.session(dayId)) },
                    onExercise = { nav.navigate(Routes.exercise(it)) },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(repo = repo, onOpen = { s -> nav.navigate(Routes.session(s.dayId, s.id)) })
            }
            composable(Routes.PLAN) {
                PlanScreen(
                    repo = repo,
                    onExercise = { nav.navigate(Routes.exercise(it)) },
                    onNewExercise = { dayId -> nav.navigate(Routes.exerciseEdit(0, dayId)) },
                )
            }
            composable(
                "session/{dayId}?sessionId={sessionId}",
                arguments = listOf(
                    navArgument("dayId") { type = NavType.LongType },
                    navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { e ->
                val dayId = e.arguments!!.getLong("dayId")
                val sid = e.arguments!!.getLong("sessionId").takeIf { it > 0 }
                SessionScreen(
                    repo = repo, dayId = dayId, sessionId = sid,
                    onBack = { nav.popBackStack() },
                    onExercise = { nav.navigate(Routes.exercise(it)) },
                )
            }
            composable("exercise/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                val id = e.arguments!!.getLong("id")
                ExerciseDetailScreen(
                    repo = repo, exerciseId = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes.exerciseEdit(id)) },
                )
            }
            composable(
                "exerciseEdit/{id}?addToDay={addToDay}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("addToDay") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { e ->
                ExerciseEditScreen(
                    repo = repo,
                    exerciseId = e.arguments!!.getLong("id"),
                    addToDayId = e.arguments!!.getLong("addToDay").takeIf { it > 0 },
                    onDone = { nav.popBackStack() },
                )
            }
        }
    }
}
