package com.jeda.processingengine.api

/** User-facing progress event. */
data class VideoProgress(
    val stage: VideoEngineStage,
    val progress: Float
)
