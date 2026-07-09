package com.jeda.photobooth360.features.event.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.jeda.photobooth360.features.event.data.EventRepository
import com.jeda.photobooth360.features.event.domain.Event
import com.jeda.photobooth360.features.event.domain.EventConfiguration

class EventViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = EventRepository(application)

    val events = repository.events

    fun createEvent(
        name: String,
        recordingSeconds: Int
    ) {
        if (name.isBlank()) return

        repository.addEvent(
            Event(
                name = name.trim(),
                configuration = EventConfiguration(
                    recordingSeconds = recordingSeconds
                )
            )
        )
    }

    fun deleteEvent(id: String) =
        repository.deleteEvent(id)

    fun getEventById(id: String): Event? =
        repository.getEventById(id)

    fun updateOverlay(
        eventId: String,
        overlayPath: String?
    ) =
        repository.updateOverlay(eventId, overlayPath)

    fun updateMusic(
        eventId: String,
        musicPath: String?
    ) =
        repository.updateMusic(eventId, musicPath)

    fun updateBoomerang(
        eventId: String,
        enabled: Boolean
    ) =
        repository.updateBoomerang(eventId, enabled)

    fun updateSlowMotion(
        eventId: String,
        enabled: Boolean
    ) =
        repository.updateSlowMotion(eventId, enabled)

    fun updateReverse(
        eventId: String,
        enabled: Boolean
    ) =
        repository.updateReverse(eventId, enabled)

    fun updateSpeedFactor(
        eventId: String,
        speed: Float
    ) =
        repository.updateSpeedFactor(eventId, speed)

    fun updateCameraFront(
        eventId: String,
        enabled: Boolean
    ) =
        repository.updateCameraFront(eventId, enabled)
}