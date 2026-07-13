package com.jeda.processingengine.pipeline

data class TimelineRenderConfig(
    val mode: TimelinePipelineMode = TimelinePipelineMode.CODEC_TEXTURE,
    val frameRate: Int = 24,
    val maxWidth: Int = 1080,
    val maxHeight: Int = 1920,
    val bitRate: Int = 6_000_000
)
