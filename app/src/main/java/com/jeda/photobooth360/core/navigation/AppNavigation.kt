package com.jeda.photobooth360.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jeda.photobooth360.features.camera.ui.CameraScreen
import com.jeda.photobooth360.features.event.ui.EventListScreen
import com.jeda.photobooth360.features.event.viewmodel.EventViewModel
import com.jeda.photobooth360.features.gallery.ui.GalleryScreen
import com.jeda.photobooth360.features.home.ui.HomeScreen
import com.jeda.photobooth360.features.settings.ui.SettingsScreen
import android.net.Uri
import com.jeda.photobooth360.features.result.ui.ResultScreen
import com.jeda.photobooth360.features.event.ui.EventVideosScreen


@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val eventViewModel: EventViewModel = viewModel()
    val events by eventViewModel.events.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.Home.route
    ) {

        composable(Routes.Home.route) {
            HomeScreen(
                onStartClick = {
                    navController.navigate(Routes.Events.route)
                },
                onGalleryClick = {
                    navController.navigate(Routes.Gallery.route)
                },
                onSettingsClick = {
                    navController.navigate(Routes.Settings.route)
                }
            )
        }

        composable(Routes.Events.route) {
            EventListScreen(
                events = events,
                onCreateEvent = { name, recordingSeconds ->
                    eventViewModel.createEvent(
                        name = name,
                        recordingSeconds = recordingSeconds
                    )
                },
                onOpenEvent = { event ->
                    navController.navigate(
                        "${Routes.EventVideos.route}/${event.id}"
                    )
                },
                onDeleteEvent = { id ->
                    eventViewModel.deleteEvent(id)
                },
                onUpdateOverlay = { eventId, overlayPath ->
                    eventViewModel.updateOverlay(eventId, overlayPath)
                },
                onUpdateMusic = { eventId, musicPath ->
                    eventViewModel.updateMusic(eventId, musicPath)
                },
                onUpdateBoomerang = { eventId, enabled ->
                    eventViewModel.updateBoomerang(eventId, enabled)
                },
                onUpdateSlowMotion = { eventId, enabled ->
                    eventViewModel.updateSlowMotion(eventId, enabled)
                },
                onUpdateReverse = { eventId, enabled ->
                    eventViewModel.updateReverse(eventId, enabled)
                },
                onUpdateCameraFront = { eventId, enabled ->
                    eventViewModel.updateCameraFront(eventId, enabled)
                },
                onUpdateSpeedFactor = { eventId, speedFactor ->
                    eventViewModel.updateSpeedFactor(eventId, speedFactor)
                }
            )
        }

        composable("${Routes.Camera.route}/{eventId}") { backStackEntry ->

            val eventId =
                backStackEntry.arguments?.getString("eventId") ?: ""

            val event = eventViewModel.getEventById(eventId)

            if (event != null) {
                CameraScreen(
                    eventName = event.name,
                    recordingSeconds = event.configuration.recordingSeconds,
                    overlayImage = event.configuration.overlayImage,
                    musicFile = event.configuration.musicFile,
                    boomerang = event.configuration.boomerang,
                    slowMotion = event.configuration.slowMotion,
                    reverse = event.configuration.reverse,
                    cameraFront = event.configuration.cameraFront,
                    speedFactor = event.configuration.speedFactor,
                    onVideoSaved = { path ->
                        navController.navigate(
                            "${Routes.Result.route}/${Uri.encode(path)}/${event.id}"
                        )
                    }
                )
            } else {
                Text("Evento no encontrado")
            }
        }

        composable(Routes.Gallery.route) {
            GalleryScreen()
        }

        composable(Routes.Settings.route) {
            SettingsScreen()
        }


        composable("${Routes.EventVideos.route}/{eventId}") { backStackEntry ->

            val eventId =
                backStackEntry.arguments?.getString("eventId") ?: ""

            val event = eventViewModel.getEventById(eventId)

            if (event != null) {
                EventVideosScreen(
                    eventName = event.name,
                    onRecordNew = {
                        navController.navigate("${Routes.Camera.route}/${event.id}")
                    },
                    onOpenVideo = { videoPath ->
                        navController.navigate(
                            "${Routes.Result.route}/${Uri.encode(videoPath)}/${event.id}"
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("Evento no encontrado")
            }
        }

        composable("${Routes.Result.route}/{videoPath}/{eventId}") { backStackEntry ->

            val videoPath =
                Uri.decode(backStackEntry.arguments?.getString("videoPath") ?: "")

            val eventId =
                backStackEntry.arguments?.getString("eventId") ?: ""

            val event = eventViewModel.getEventById(eventId)

            if (event != null) {
                ResultScreen(
                    videoPath = videoPath,
                    eventName = event.name,
                    recordingSeconds = event.configuration.recordingSeconds,
                    onRecordAgain = {
                        navController.navigate("${Routes.Camera.route}/$eventId")
                    },
                    onBackToEvents = {
                        navController.navigate(Routes.Events.route)
                    }
                )
            } else {
                Text("Evento no encontrado")
            }
        }


    }
}