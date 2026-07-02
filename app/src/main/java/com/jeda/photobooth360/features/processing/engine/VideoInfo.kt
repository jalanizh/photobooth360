package com.jeda.photobooth360.features.processing.engine

data class VideoInfo(
    val width: Int,
    val height: Int,
    val durationUs: Long,
    val frameRate: Int,
    val mimeType: String
)