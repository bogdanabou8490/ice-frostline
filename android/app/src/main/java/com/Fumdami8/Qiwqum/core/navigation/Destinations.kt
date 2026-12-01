package com.Fumdami8.Qiwqum.core.navigation

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val daily: Boolean, val sessionId: Long) : Screen

    data class GameOver(val sessionId: Long) : Screen

    data object TripPlan : Screen

    data object Collection : Screen

    data object Progress : Screen

    data object Daily : Screen

    data object Settings : Screen
}
