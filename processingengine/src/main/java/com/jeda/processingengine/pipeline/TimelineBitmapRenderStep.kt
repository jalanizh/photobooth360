package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineRenderPlanner
import java.io.File

class TimelineBitmapRenderStep(
    private val timeline: Timeline,
    private val overlayPath: String?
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

            val overlayBitmap = OverlayBitmapLoader().load(overlayPath)
            val composer = TimelineFrameComposer()
            val reader = TimelineFrameReader()
            val frameMap = linkedMapOf<Int, android.graphics.Bitmap>()

            reader.readFrames(
                inputFile = inputFile,
                frames = plan.frames,
                onFrameRead = { frame, bitmap ->
                    val composed = composer.compose(
                        frame = bitmap,
                        overlay = overlayBitmap,
                        width = metadata.width,
                        height = metadata.height
                    )

                    frameMap[frame.outputFrameIndex] = composed
                    bitmap.recycle()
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

            frameMap.values.forEach {
                if (!it.isRecycled) it.recycle()
            }

            overlayBitmap?.let {
                if (!it.isRecycled) it.recycle()
            }

            if (success) {
                onSuccess(outputFile)
            }

        } catch (e: Exception) {
            onError(e.message ?: "Error renderizando timeline con overlay", e)
        }
    }
}
