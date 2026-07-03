package com.jeda.processingengine.core
import com.jeda.processingengine.api.timeline.Timeline


/**
 * Public configuration for the video engine.
 *
 * Processing order:
 * 1. Timing effects: slow motion / speed.
 * 2. Direction effects: reverse / boomerang.
 * 3. Visual effects: overlay.
 * 4. Audio replacement: music.
 */
data class VideoEngineConfig(
    val targetWidth: Int? = null,
    val targetHeight: Int? = null,
    val frameRate: Int = 30,
    val bitRate: Int = 12_000_000,
    val slowMotion: Boolean = false,
    val speedFactor: Float = 1f,
    val reverse: Boolean = false,
    val boomerang: Boolean = false,
    val overlayPath: String? = null,
    val musicPath: String? = null,
    val removeOriginalAudio: Boolean = true,
    val loopMusic: Boolean = true,
    val timeline: Timeline? = null
) {
    fun normalized(): VideoEngineConfig {
        val safeSpeed = when {
            speedFactor <= 0f -> 1f
            speedFactor > 4f -> 4f
            else -> speedFactor
        }

        return copy(
            frameRate = frameRate.coerceIn(15, 60),
            bitRate = bitRate.coerceAtLeast(2_000_000),
            speedFactor = safeSpeed
        )
    }
}
