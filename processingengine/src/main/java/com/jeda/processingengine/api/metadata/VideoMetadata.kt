package com.jeda.processingengine.api.metadata

data class VideoMetadata(
    val width: Int,
    val height: Int,
    val rotation: Int,
    val durationMs: Long,
    val durationUs: Long,
    val frameRate: Int,
    val bitRate: Int,
    val mimeType: String
)
