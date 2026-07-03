package com.jeda.processingengine.pipeline

data class TimelineFrameRequest(
    val outputFrameIndex: Int,
    val outputTimeUs: Long,
    val sourceTimeUs: Long
)
