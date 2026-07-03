package com.jeda.processingengine.api.timeline

data class TimelineClip(
    val startMs: Long,
    val endMs: Long,
    val speed: Float = 1f,
    val direction: TimelineDirection = TimelineDirection.FORWARD
)