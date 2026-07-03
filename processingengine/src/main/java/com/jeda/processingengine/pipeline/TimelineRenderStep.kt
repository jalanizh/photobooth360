package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineRenderPlanner
import java.io.File

class TimelineRenderStep(
    private val timeline: Timeline
) {

    fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            val metadata = VideoMetadataReader().read(inputFile)

            val plan = TimelineRenderPlanner().buildPlan(
                timeline = timeline,
                frameRate = metadata.frameRate.coerceIn(15, 30)
            )

            val reader = TimelineFrameReader()
            val frameMap = mutableMapOf<Int, android.graphics.Bitmap>()

            reader.readFrames(
                inputFile = inputFile,
                frames = plan.frames,
                onFrameRead = { frame, bitmap ->
                    frameMap[frame.outputFrameIndex] = bitmap
                },
                onProgress = { progress ->
                    onProgress(progress * 0.5f)
                }
            )

            val encoder = TimelineBitmapEncoder()

            val success = encoder.encode(
                inputFile = inputFile,
                outputFile = outputFile,
                plan = plan,
                width = metadata.width,
                height = metadata.height,
                bitRate = if (metadata.bitRate > 0) metadata.bitRate else 8_000_000,
                onProgress = { progress ->
                    onProgress(0.5f + progress * 0.5f)
                },
                onError = onError,
                frameProvider = { frameIndex ->
                    frameMap[frameIndex]
                }
            )

            if (success) {
                onSuccess(outputFile)
            }

        } catch (e: Exception) {
            onError(e.message ?: "Error renderizando timeline", e)
        }
    }
}