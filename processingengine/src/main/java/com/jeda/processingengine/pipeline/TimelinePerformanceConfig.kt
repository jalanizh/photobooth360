package com.jeda.processingengine.pipeline

data class TimelinePerformanceConfig(
    val frameRate: Int = 15,
    val bitRate: Int = 6_000_000,
    val maxWidth: Int = 720,
    val maxHeight: Int = 1280
)
