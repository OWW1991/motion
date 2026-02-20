package com.motion.planner.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.motion.planner.presentation.auth.AuthScreen
import com.motion.planner.presentation.calendar.CalendarScreen
import com.motion.planner.presentation.dashboard.DashboardScreen
import com.motion.planner.presentation.tasks.AddTaskScreen
import com.motion.planner.presentation.tasks.TasksScreen

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Dashboard : Screen("dashboard")
    data object Tasks : Screen("tasks")
    data object AddTask : Screen("tasks/add")
    data object Calendar : Screen("calendar")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dzis", Icons.Default.Dashboard),
    BottomNavItem(Screen.Tasks, "Zadania", Icons.Default.TaskAlt),
    BottomNavItem(Screen.Calendar, "Kalendarz", Icons.Default.CalendarMonth)
)

private val bottomNavRoutes = setOf(Screen.Dashboard.route, Screen.Tasks.route, Screen.Calendar.route)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    var currentAccount by rememberSaveable { mutableStateOf<GoogleSignInAccount?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Auth.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onAuthenticated = { account ->
                        currentAccount = account
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                currentAccount?.let { account ->
                    DashboardScreen(account = account)
                }
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    onAddTask = { navController.navigate(Screen.AddTask.route) }
                )
            }

            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Calendar.route) {
                currentAccount?.let { account ->
                    CalendarScreen(account = account)
                }
            }
        }
    }
}
