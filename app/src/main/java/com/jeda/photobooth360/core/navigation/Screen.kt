package com.jeda.photobooth360.core.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object Camera : Screen("camera")

    data object Gallery : Screen("gallery")

    data object Settings : Screen("settings")
}