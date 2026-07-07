package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.graphics.Matrix
import android.media.MediaMetadataRetriever
import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineRenderPlanner
import com.jeda.processingengine.util.EngineLogger
import java.io.File
import kotlin.math.min

class TimelineStreamRenderStep(
    private val timeline: Timeline,
    private val performanceConfig: TimelinePerformanceConfig = TimelinePerformanceConfig()
) {

    fun execute(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        val retriever = MediaMetadataRetriever()

        try {
            val metadata = VideoMetadataReader().read(inputFile)

            val outputSize = calculateOutputSize(
                sourceWidth = metadata.width,
                sourceHeight = metadata.height,
                maxWidth = performanceConfig.maxWidth,
                maxHeight = performanceConfig.maxHeight
            )

            val plan = TimelineRenderPlanner().buildPlan(
                timeline = timeline,
                frameRate = performanceConfig.frameRate
            )

            retriever.setDataSource(inputFile.absolutePath)

            EngineLogger.d("FrameCount = ${plan.frames.size}")
            EngineLogger.d("Timeline clips = ${timeline.clips.size}")
            val encoder = StreamingBitmapVideoEncoder()
            val success = encoder.encode(
                outputFile = outputFile,
                width = outputSize.first,
                height = outputSize.second,
                frameRate = performanceConfig.frameRate,
                bitRate = performanceConfig.bitRate,
                frameCount = plan.frames.size,
                onProgress = onProgress,
                onError = onError,
                frameProvider = { index ->
                    val frame = plan.frames[index]
                    val bitmap = retriever.getFrameAtTime(
                        frame.sourceTimeUs,
                        MediaMetadataRetriever.OPTION_CLOSEST
                    ) ?: return@encode null

                    val scaled = scaleBitmap(bitmap, outputSize.first, outputSize.second)
                    if (scaled !== bitmap) {
                        bitmap.recycle()
                    }
                    scaled
                }
            )

            if (success) {
                onSuccess(outputFile)
            }
        } catch (e: Exception) {
            onError(e.message ?: "Error renderizando timeline optimizado", e)
        } finally {
            retriever.release()
        }
    }

    private fun calculateOutputSize(
        sourceWidth: Int,
        sourceHeight: Int,
        maxWidth: Int,
        maxHeight: Int
    ): Pair<Int, Int> {
        if (sourceWidth <= 0 || sourceHeight <= 0) return maxWidth to maxHeight

        val sourceRatio = sourceWidth.toFloat() / sourceHeight.toFloat()
        val targetRatio = maxWidth.toFloat() / maxHeight.toFloat()

        return if (sourceRatio > targetRatio) {
            val width = maxWidth
            val height = (maxWidth / sourceRatio).toInt().coerceAtLeast(2)
            makeEven(width) to makeEven(height)
        } else {
            val height = maxHeight
            val width = (maxHeight * sourceRatio).toInt().coerceAtLeast(2)
            makeEven(width) to makeEven(height)
        }
    }

    private fun makeEven(value: Int): Int {
        return if (value % 2 == 0) value else value - 1
    }

    private fun scaleBitmap(bitmap: Bitmap, width: Int, height: Int): Bitmap {
        if (bitmap.width == width && bitmap.height == height) return bitmap

        return Bitmap.createScaledBitmap(
            bitmap,
            width,
            height,
            true
        )
    }
}
