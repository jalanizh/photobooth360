package com.jeda.processingengine.api.timeline

data class TimelineFrame(
    val outputFrameIndex: Int,
    val outputTimeUs: Long,
    val sourceTimeUs: Long
)