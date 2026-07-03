package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.metadata.VideoMetadataReader
import com.jeda.processingengine.api.timeline.Timeline
import java.io.File

/**
 * Paso centralizado para el timeline.
 *
 * Versión actual:
 * - Construye el plan de timeline.
 * - Decide si usa el modo compatible o el modo codec.
 * - Mantiene el API estable para reemplazar internamente el render sin tocar el resto del pipeline.
 *
 * Nota: si en tu proyecto ya existe TimelineCodecRenderStep, este step lo usa como ruta CODEC_TEXTURE.
 * Si no existe o falla, cae a TimelineStreamRenderStep como compatibilidad.
 */
class TimelineCodecPipelineStep(
    private val timeline: Timeline,
    private val config: TimelineRenderConfig = TimelineRenderConfig()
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
            val frameRate = config.frameRate.coerceIn(15, 30)

            when (config.mode) {
                TimelinePipelineMode.CODEC_TEXTURE -> {
                    runCodecTexture(
                        inputFile = inputFile,
                        outputFile = outputFile,
                        onProgress = onProgress,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }

                TimelinePipelineMode.BITMAP_COMPAT -> {
                    runBitmapCompat(
                        inputFile = inputFile,
                        outputFile = outputFile,
                        onProgress = onProgress,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }
            }
        } catch (e: Exception) {
            onError(e.message ?: "Error ejecutando timeline codec pipeline", e)
        }
    }

    private fun runCodecTexture(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        try {
            TimelineCodecRenderStep(
                timeline = timeline
            ).execute(
                inputFile = inputFile,
                outputFile = outputFile,
                onProgress = onProgress,
                onSuccess = onSuccess,
                onError = { message, throwable ->
                    // Fallback temporal mientras terminamos el render texture-to-texture.
                    runBitmapCompat(
                        inputFile = inputFile,
                        outputFile = outputFile,
                        onProgress = onProgress,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }
            )
        } catch (e: Exception) {
            runBitmapCompat(
                inputFile = inputFile,
                outputFile = outputFile,
                onProgress = onProgress,
                onSuccess = onSuccess,
                onError = onError
            )
        }
    }

    private fun runBitmapCompat(
        inputFile: File,
        outputFile: File,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String, Throwable?) -> Unit
    ) {
        TimelineStreamRenderStep(
            timeline = timeline,
            performanceConfig = TimelinePerformanceConfig(
                frameRate = config.frameRate,
                maxWidth = config.maxWidth,
                maxHeight = config.maxHeight,
                bitRate = config.bitRate
            )
        ).execute(
            inputFile = inputFile,
            outputFile = outputFile,
            onProgress = onProgress,
            onSuccess = onSuccess,
            onError = onError
        )
    }
}
