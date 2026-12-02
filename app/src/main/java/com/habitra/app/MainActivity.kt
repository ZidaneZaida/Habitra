package com.habitra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.habitra.app.core.designsystem.theme.HabitraTheme
import com.habitra.app.ui.component.HabitraBottomNav
import com.habitra.app.ui.navigation.NavDestination
import com.habitra.app.ui.screen.AddHabitScreen
import com.habitra.app.ui.screen.DashboardScreen
import com.habitra.app.ui.screen.HabitDetailScreen
import com.habitra.app.ui.screen.SettingsScreen
import com.habitra.app.ui.screen.TodayScreen

/**
 * Main Activity of Habitra.
 * Edge-to-edge enabled and hosts the type-safe navigation graph.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HabitraTheme {
                HabitraApp()
            }
        }
    }
}

/**
 * Navigation shell: bottom bar is shown only on the three top-level destinations.
 */
@Composable
private fun HabitraApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val selectedTab = when {
        destination?.hasRoute(NavDestination.Today::class) == true -> NavDestination.Today
        destination?.hasRoute(NavDestination.Dashboard::class) == true -> NavDestination.Dashboard
        destination?.hasRoute(NavDestination.Settings::class) == true -> NavDestination.Settings
        else -> null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (selectedTab != null) {
                HabitraBottomNav(
                    currentDestination = selectedTab,
                    onNavigate = { target ->
                        navController.navigate(target) {
                            popUpTo(NavDestination.Today) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.Today,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<NavDestination.Today> {
                TodayScreen(
                    onAddHabitClick = { navController.navigate(NavDestination.AddHabit()) },
                    onHabitClick = { habitId -> navController.navigate(NavDestination.Detail(habitId)) }
                )
            }
            composable<NavDestination.Dashboard> {
                DashboardScreen()
            }
            composable<NavDestination.Settings> {
                SettingsScreen()
            }
            composable<NavDestination.AddHabit> { entry ->
                val route = entry.toRoute<NavDestination.AddHabit>()
                AddHabitScreen(
                    habitId = route.habitId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable<NavDestination.Detail> { entry ->
                val route = entry.toRoute<NavDestination.Detail>()
                HabitDetailScreen(
                    habitId = route.habitId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(NavDestination.AddHabit(route.habitId)) }
                )
            }
        }
    }
}

