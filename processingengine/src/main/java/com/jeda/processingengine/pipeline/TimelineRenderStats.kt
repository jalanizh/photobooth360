package com.jeda.processingengine.pipeline

data class TimelineRenderStats(
    val frameCount: Int,
    val durationUs: Long,
    val frameRate: Int,
    val elapsedMs: Long
)
