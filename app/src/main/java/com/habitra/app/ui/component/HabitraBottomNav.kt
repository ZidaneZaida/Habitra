package com.habitra.app.ui.component

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.ui.navigation.NavDestination

/**
 * Bottom navigation bar with quiet luxury AMOLED styling.
 *
 * @param currentDestination Current active route destination.
 * @param onNavigate Callback invoked when a tab is selected.
 */
@Composable
fun HabitraBottomNav(
    currentDestination: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = HabitraSurface,
        modifier = modifier.height(78.dp)
    ) {
        NavigationBarItem(
            selected = currentDestination is NavDestination.Today,
            onClick = { onNavigate(NavDestination.Today) },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Hari Ini") },
            label = { Text("Hari Ini", fontSize = 14.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitraEmerald,
                selectedTextColor = HabitraEmerald,
                indicatorColor = HabitraBlack,
                unselectedIconColor = HabitraTextSecondary,
                unselectedTextColor = HabitraTextSecondary
            )
        )
        NavigationBarItem(
            selected = currentDestination is NavDestination.Dashboard,
            onClick = { onNavigate(NavDestination.Dashboard) },
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Dashboard") },
            label = { Text("Dashboard", fontSize = 14.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitraEmerald,
                selectedTextColor = HabitraEmerald,
                indicatorColor = HabitraBlack,
                unselectedIconColor = HabitraTextSecondary,
                unselectedTextColor = HabitraTextSecondary
            )
        )
        NavigationBarItem(
            selected = currentDestination is NavDestination.Settings,
            onClick = { onNavigate(NavDestination.Settings) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
            label = { Text("Pengaturan", fontSize = 14.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = HabitraEmerald,
                selectedTextColor = HabitraEmerald,
                indicatorColor = HabitraBlack,
                unselectedIconColor = HabitraTextSecondary,
                unselectedTextColor = HabitraTextSecondary
            )
        )
    }
}
