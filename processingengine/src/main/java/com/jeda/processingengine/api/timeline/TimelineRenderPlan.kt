package com.jeda.processingengine.api.timeline

data class TimelineRenderPlan(
    val frames: List<TimelineFrame>,
    val frameRate: Int,
    val durationUs: Long
)