package com.jeda.photobooth360.core.navigation

sealed class Routes(val route: String) {
    data object Home : Routes("home")
    data object Events : Routes("events")
    data object Camera : Routes("camera")
    data object Gallery : Routes("gallery")
    data object Settings : Routes("settings")

    data object Result : Routes("result")
    object EventVideos : Routes("event_videos")
}