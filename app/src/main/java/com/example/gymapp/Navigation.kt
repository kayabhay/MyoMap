package com.example.gymapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gymapp.ui.dashboard.DashboardScreen
import com.example.gymapp.ui.dashboard.DashboardViewModel
import com.example.gymapp.ui.dashboard.DashboardViewModelFactory
import com.example.gymapp.ui.diet.DietScreen
import com.example.gymapp.ui.diet.DietViewModel
import com.example.gymapp.ui.diet.DietViewModelFactory
import com.example.gymapp.ui.profile.UserProfileViewModel
import com.example.gymapp.ui.profile.UserProfileViewModelFactory
import com.example.gymapp.ui.workouts.ExerciseViewModel
import com.example.gymapp.ui.workouts.ExerciseViewModelFactory
import com.example.gymapp.ui.workouts.WorkoutsScreen
import com.example.gymapp.ui.settings.SettingsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object Workouts : Screen("workouts", "Workouts", Icons.Default.List)
    object Diet : Screen("diet", "Diet", Icons.Default.Favorite)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as GymApplication
    val repository = app.repository

    val userProfileViewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModelFactory(repository)
    )
    val exerciseViewModel: ExerciseViewModel = viewModel(
        factory = ExerciseViewModelFactory(repository)
    )
    val dietViewModel: DietViewModel = viewModel(
        factory = DietViewModelFactory(repository)
    )
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModelFactory(repository)
    )

    val items = listOf(
        Screen.Dashboard,
        Screen.Workouts,
        Screen.Diet,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(viewModel = dashboardViewModel)
            }
            composable(Screen.Workouts.route) {
                WorkoutsScreen(viewModel = exerciseViewModel)
            }
            composable(Screen.Diet.route) {
                DietScreen(viewModel = dietViewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = userProfileViewModel)
            }
        }
    }
}
