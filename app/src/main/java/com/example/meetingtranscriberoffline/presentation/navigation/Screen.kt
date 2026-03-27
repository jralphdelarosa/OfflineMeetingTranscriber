package com.example.meetingtranscriberoffline.presentation.navigation

/**
 * Created by John Ralph Dela Rosa on 3/23/2026.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Recording : Screen("recording")
    object Result : Screen("result/{meetingId}")
}