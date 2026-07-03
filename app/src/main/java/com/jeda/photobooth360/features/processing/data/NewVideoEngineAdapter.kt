package com.jeda.photobooth360.features.processing.data

import android.content.Context
import com.jeda.processingengine.api.ProcessingQuality
import com.jeda.processingengine.api.VideoEngine
import com.jeda.processingengine.api.VideoEngineCallback
import com.jeda.processingengine.api.VideoEngineConfig
import com.jeda.processingengine.api.VideoMusic
import com.jeda.processingengine.api.VideoOverlay
import com.jeda.processingengine.api.VideoProcessingRequest
import com.jeda.processingengine.api.VideoProcessingResult
import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineTemplate
import java.io.File

class NewVideoEngineAdapter(
    context: Context
) {
    private val appContext = context.applicationContext

    private val engine = VideoEngine
        .builder(appContext)
        .workingDirectory(File(appContext.cacheDir, "processing-engine"))
        .build()

    fun process(
        inputVideo: File,
        options: VideoProcessingOptions,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val metadata = VideoMetadataReader().read(inputVideo)

            val timeline: Timeline? =
                if (options.boomerang) {
                    TimelineTemplate.touchPixStyle(metadata.durationMs)
                } else {
                    null
                }

            val overlay = options.overlayImagePath
                ?.takeIf { it.isNotBlank() }
                ?.let { File(it) }
                ?.takeIf { it.exists() }
                ?.let { VideoOverlay(file = it) }

            val music = options.musicFilePath
                ?.takeIf { it.isNotBlank() }
                ?.let { File(it) }
                ?.takeIf { it.exists() }
                ?.let {
                    VideoMusic(
                        file = it,
                        loop = true,
                        removeOriginalAudio = true
                    )
                }

            val config = VideoEngineConfig(
                slowMotion = options.slowMotion,
                speedFactor = options.speedFactor,
                reverse = options.reverse,
                boomerang = options.boomerang,
                overlay = overlay,
                music = music,
                timeline = timeline
            ).withQuality(ProcessingQuality.HD_720P)

            val request = VideoProcessingRequest(
                inputFile = inputVideo,
                outputFile = outputVideo,
                config = config
            )

            engine.process(
                request = request,
                callback = object : VideoEngineCallback {

                    override fun onCompleted(result: VideoProcessingResult) {
                        onSuccess(result.outputFile)
                    }

                    override fun onError(
                        message: String,
                        throwable: Throwable?
                    ) {
                        onError(message)
                    }
                }
            )

        } catch (e: Exception) {
            onError(e.message ?: "Error procesando video")
        }
    }
}