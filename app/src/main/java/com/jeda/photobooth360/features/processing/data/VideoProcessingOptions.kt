package com.jeda.photobooth360.features.processing.data

data class VideoProcessingOptions(
    val overlayImagePath: String?,
    val musicFilePath: String?,
    val slowMotion: Boolean,
    val reverse: Boolean,
    val boomerang: Boolean,
    val speedFactor: Float
)