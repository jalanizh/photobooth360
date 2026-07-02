package com.jeda.photobooth360.features.event.data

import com.jeda.photobooth360.features.event.domain.Event
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class EventRepository {

    private val _events = MutableStateFlow<List<Event>>(emptyList())

    val events: StateFlow<List<Event>> = _events

    fun addEvent(event: Event) {
        _events.value = _events.value + event
    }

    fun deleteEvent(id: String) {
        _events.value = _events.value.filter { it.id != id }
    }

    fun getEventById(id: String): Event? {
        return _events.value.firstOrNull { it.id == id }
    }

    fun updateOverlay(
        eventId: String,
        overlayPath: String?
    ) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        overlayImage = overlayPath
                    )
                )
            } else {
                event
            }
        }
    }
    fun updateMusic(
        eventId: String,
        musicPath: String?
    ) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        musicFile = musicPath
                    )
                )
            } else {
                event
            }
        }
    }

    fun updateBoomerang(
        eventId: String,
        enabled: Boolean
    ) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        boomerang = enabled
                    )
                )
            } else {
                event
            }
        }
    }
    fun updateSlowMotion(eventId: String, enabled: Boolean) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        slowMotion = enabled
                    )
                )
            } else event
        }
    }

    fun updateReverse(eventId: String, enabled: Boolean) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        reverse = enabled
                    )
                )
            } else event
        }
    }

    fun updateSpeedFactor(eventId: String, speedFactor: Float) {
        _events.value = _events.value.map { event ->
            if (event.id == eventId) {
                event.copy(
                    configuration = event.configuration.copy(
                        speedFactor = speedFactor
                    )
                )
            } else event
        }
    }

}