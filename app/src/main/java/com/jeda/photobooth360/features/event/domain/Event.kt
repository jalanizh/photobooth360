package com.jeda.photobooth360.features.event.domain

import java.util.UUID

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val configuration: EventConfiguration = EventConfiguration()
)