package com.jeda.photobooth360.features.event.viewmodel

import androidx.lifecycle.ViewModel
import com.jeda.photobooth360.features.event.data.EventRepository
import com.jeda.photobooth360.features.event.domain.Event
import com.jeda.photobooth360.features.event.domain.EventConfiguration

class EventViewModel : ViewModel() {

    private val repository = EventRepository()

    val events = repository.events

    fun createEvent(
        name: String,
        recordingSeconds: Int
    ) {
        if (name.isBlank()) return

        val event = Event(
            name = name.trim(),
            configuration = EventConfiguration(
                recordingSeconds = recordingSeconds
            )
        )

        repository.addEvent(event)
    }

    fun deleteEvent(id: String) {
        repository.deleteEvent(id)
    }

    fun getEventById(id: String): Event? {
        return repository.getEventById(id)
    }

    fun updateOverlay(
        eventId: String,
        overlayPath: String?
    ) {
        repository.updateOverlay(
            eventId = eventId,
            overlayPath = overlayPath
        )
    }

    fun updateMusic(
        eventId: String,
        musicPath: String?
    ) {
        repository.updateMusic(
            eventId = eventId,
            musicPath = musicPath
        )
    }

    fun updateBoomerang(
        eventId: String,
        enabled: Boolean
    ) {
        repository.updateBoomerang(eventId, enabled)
    }

    fun updateSlowMotion(eventId: String, enabled: Boolean) {
        repository.updateSlowMotion(eventId, enabled)
    }

    fun updateReverse(eventId: String, enabled: Boolean) {
        repository.updateReverse(eventId, enabled)
    }

    fun updateSpeedFactor(eventId: String, speedFactor: Float) {
        repository.updateSpeedFactor(eventId, speedFactor)
    }

}