package com.jeda.processingengine.api
import com.jeda.processingengine.api.timeline.Timeline

/**
 * Public processing configuration used by the app module.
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
    val overlay: VideoOverlay? = null,
    val music: VideoMusic? = null,
    val timeline: Timeline? = null
) {
    fun withQuality(quality: ProcessingQuality): VideoEngineConfig {
        return copy(
            targetWidth = quality.width,
            targetHeight = quality.height,
            frameRate = quality.frameRate,
            bitRate = quality.bitRate
        )
    }

    internal fun toCore(): com.jeda.processingengine.core.VideoEngineConfig {
        return com.jeda.processingengine.core.VideoEngineConfig(
            targetWidth = targetWidth,
            targetHeight = targetHeight,
            frameRate = frameRate,
            bitRate = bitRate,
            slowMotion = slowMotion,
            speedFactor = speedFactor,
            reverse = reverse,
            boomerang = boomerang,
            overlayPath = overlay?.file?.absolutePath,
            musicPath = music?.file?.absolutePath,
            removeOriginalAudio = music?.removeOriginalAudio ?: true,
            loopMusic = music?.loop ?: true,
            timeline = timeline
        )
    }

    companion object {
        fun fromPreset(
            preset: ProcessingPreset,
            quality: ProcessingQuality = ProcessingQuality.FHD_1080P,
            overlay: VideoOverlay? = null,
            music: VideoMusic? = null
        ): VideoEngineConfig {
            val base = VideoEngineConfig(
                targetWidth = quality.width,
                targetHeight = quality.height,
                frameRate = quality.frameRate,
                bitRate = quality.bitRate,
                overlay = overlay,
                music = music
            )

            return when (preset) {
                ProcessingPreset.BASIC -> base
                ProcessingPreset.SLOW_MOTION -> base.copy(
                    slowMotion = true,
                    speedFactor = 0.5f
                )
                ProcessingPreset.REVERSE -> base.copy(
                    slowMotion = true,
                    speedFactor = 0.5f,
                    reverse = true
                )
                ProcessingPreset.BOOMERANG -> base.copy(
                    slowMotion = true,
                    speedFactor = 0.5f,
                    reverse = true,
                    boomerang = true

                )
            }
        }
    }
}
