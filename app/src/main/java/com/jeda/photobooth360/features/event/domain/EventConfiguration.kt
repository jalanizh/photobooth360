
package com.jeda.photobooth360.features.event.domain

data class EventConfiguration(
    val recordingSeconds: Int = 8,
    val overlayImage: String? = null,
    val musicFile: String? = null,

    val boomerang: Boolean = false,
    val slowMotion: Boolean = true,
    val reverse: Boolean = true,
    val speedFactor: Float = 0.5f,

    val cameraFront: Boolean = false
)