package com.jeda.photobooth360.features.event.data

import android.content.ContentValues
import android.content.Context
import com.jeda.photobooth360.features.event.data.local.EventDatabaseHelper
import com.jeda.photobooth360.features.event.domain.Event
import com.jeda.photobooth360.features.event.domain.EventConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventRepository(
    context: Context
) {
    private val dbHelper = EventDatabaseHelper(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    init {
        loadEvents()
    }

    fun addEvent(event: Event) {
        scope.launch {
            dbHelper.writableDatabase.insertWithOnConflict(
                "events",
                null,
                event.toContentValues(),
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
            )
            loadEvents()
        }
    }

    fun deleteEvent(id: String) {
        scope.launch {
            dbHelper.writableDatabase.delete(
                "events",
                "id = ?",
                arrayOf(id)
            )
            loadEvents()
        }
    }

    fun getEventById(id: String): Event? {
        return _events.value.firstOrNull { it.id == id }
    }

    fun updateOverlay(eventId: String, overlayPath: String?) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(overlayImage = overlayPath))
        }
    }

    fun updateMusic(eventId: String, musicPath: String?) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(musicFile = musicPath))
        }
    }

    fun updateBoomerang(eventId: String, enabled: Boolean) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(boomerang = enabled))
        }
    }

    fun updateSlowMotion(eventId: String, enabled: Boolean) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(slowMotion = enabled))
        }
    }

    fun updateReverse(eventId: String, enabled: Boolean) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(reverse = enabled))
        }
    }

    fun updateSpeedFactor(eventId: String, speedFactor: Float) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(speedFactor = speedFactor))
        }
    }

    fun updateCameraFront(eventId: String, enabled: Boolean) {
        updateEvent(eventId) {
            it.copy(configuration = it.configuration.copy(cameraFront = enabled))
        }
    }

    private fun updateEvent(
        eventId: String,
        transform: (Event) -> Event
    ) {
        scope.launch {
            val current = getEventById(eventId) ?: return@launch
            val updated = transform(current)

            dbHelper.writableDatabase.update(
                "events",
                updated.toContentValues(),
                "id = ?",
                arrayOf(eventId)
            )

            loadEvents()
        }
    }

    private fun loadEvents() {
        val list = mutableListOf<Event>()

        val cursor = dbHelper.readableDatabase.rawQuery(
            """
            SELECT 
                id,
                name,
                createdAt,
                recordingSeconds,
                overlayImage,
                musicFile,
                boomerang,
                slowMotion,
                reverse,
                speedFactor,
                cameraFront
            FROM events
            ORDER BY createdAt DESC
            """.trimIndent(),
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Event(
                        id = it.getString(0),
                        name = it.getString(1),
                        createdAt = it.getLong(2),
                        configuration = EventConfiguration(
                            recordingSeconds = it.getInt(3),
                            overlayImage = it.getString(4),
                            musicFile = it.getString(5),
                            boomerang = it.getInt(6) == 1,
                            slowMotion = it.getInt(7) == 1,
                            reverse = it.getInt(8) == 1,
                            speedFactor = it.getFloat(9),
                            cameraFront = it.getInt(10) == 1
                        )
                    )
                )
            }
        }

        _events.value = list
    }

    private fun Event.toContentValues(): ContentValues {
        return ContentValues().apply {
            put("id", id)
            put("name", name)
            put("createdAt", createdAt)
            put("recordingSeconds", configuration.recordingSeconds)
            put("overlayImage", configuration.overlayImage)
            put("musicFile", configuration.musicFile)
            put("boomerang", if (configuration.boomerang) 1 else 0)
            put("slowMotion", if (configuration.slowMotion) 1 else 0)
            put("reverse", if (configuration.reverse) 1 else 0)
            put("speedFactor", configuration.speedFactor)
            put("cameraFront", if (configuration.cameraFront) 1 else 0)
        }
    }
}