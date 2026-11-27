package com.habitra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.habitra.app.core.designsystem.theme.HabitraTheme
import com.habitra.app.ui.component.HabitraBottomNav
import com.habitra.app.ui.navigation.NavDestination
import com.habitra.app.ui.screen.DashboardScreen
import com.habitra.app.ui.screen.SettingsScreen
import com.habitra.app.ui.screen.TodayScreen

/**
 * Main Activity of Habitra.
 * Edge-to-edge enabled and hosts the HabitraTheme scaffold.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HabitraTheme {
                var currentDestination by remember { mutableStateOf<NavDestination>(NavDestination.Today) }

                Scaffold(
                    bottomBar = {
                        HabitraBottomNav(
                            currentDestination = currentDestination,
                            onNavigate = { destination ->
                                currentDestination = destination
                            }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    when (currentDestination) {
                        is NavDestination.Today -> TodayScreen(
                            onAddHabitClick = { /* Will open AddHabitScreen */ },
                            onHabitClick = { habitId -> /* Will open DetailScreen */ },
                            modifier = Modifier.padding(innerPadding)
                        )
                        is NavDestination.Dashboard -> DashboardScreen(
                            modifier = Modifier.padding(innerPadding)
                        )
                        is NavDestination.Settings -> SettingsScreen(
                            modifier = Modifier.padding(innerPadding)
                        )
                        else -> TodayScreen(
                            onAddHabitClick = { },
                            onHabitClick = { },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
