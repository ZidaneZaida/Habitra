package com.habitra.app.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes for Habitra.
 */
sealed interface NavDestination {

    @Serializable
    data object Today : NavDestination

    @Serializable
    data object Dashboard : NavDestination

    @Serializable
    data object Settings : NavDestination

    @Serializable
    data class AddHabit(val habitId: String? = null) : NavDestination

    @Serializable
    data class Detail(val habitId: String) : NavDestination
}
