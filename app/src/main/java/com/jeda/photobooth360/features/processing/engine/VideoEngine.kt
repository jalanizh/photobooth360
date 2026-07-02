package com.jeda.photobooth360.features.processing.engine

import java.io.File

class VideoEngine {

    private val trackReader = VideoTrackReader()

    fun process(
        inputVideo: File,
        outputVideo: File,
        config: VideoEngineConfig,
        onProgress: (Float) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            VideoEngineLogger.d("Iniciando VideoEngine")
            VideoEngineLogger.d("Input: ${inputVideo.absolutePath}")
            VideoEngineLogger.d("Output: ${outputVideo.absolutePath}")

            val info = trackReader.readVideoInfo(inputVideo)

            VideoEngineLogger.d("Video info: $info")

            // Por ahora solo validamos lectura.
            // Siguiente fase: Decoder + Encoder.
            onProgress(1f)
            onSuccess(inputVideo)

        } catch (e: Exception) {
            VideoEngineLogger.e("Error en VideoEngine", e)
            onError(e.message ?: "Error procesando video")
        }
    }
}