package com.jeda.photobooth360.features.processing.engine

data class VideoEngineConfig(
    val width: Int = 1080,
    val height: Int = 1920,
    val frameRate: Int = 30,
    val bitRate: Int = 12_000_000,
    val slowMotion: Boolean = false,
    val speedFactor: Float = 1f,
    val reverse: Boolean = false,
    val boomerang: Boolean = false,
    val overlayPath: String? = null,
    val musicPath: String? = null
)