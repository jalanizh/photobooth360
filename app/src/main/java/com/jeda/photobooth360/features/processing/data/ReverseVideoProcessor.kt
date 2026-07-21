package com.jeda.photobooth360.features.processing.data

import android.util.Log
import java.io.File

class ReverseVideoProcessor {

    fun process(
        inputVideo: File,
        outputVideo: File,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            Log.d("PhotoBooth360", "Iniciando reverse: ${inputVideo.absolutePath}")

            val extractor = FrameExtractor()

            val frames = extractor.extractFrames(
                videoFile = inputVideo,
                frameIntervalMs = 150L
            )

            if (frames.isEmpty()) {
                onError("No se pudieron extraer frames del video")
                return
            }

            val reversedFrames = frames.reversed()

            val width = reversedFrames.first().width
            val height = reversedFrames.first().height

            BitmapVideoEncoder().encode(
                bitmaps = reversedFrames,
                outputFile = outputVideo,
                width = width,
                height = height,
                frameRate = 15,
                bitRate = 8_000_000
            )

            frames.forEach { it.recycle() }

            Log.d("PhotoBooth360", "Reverse creado: ${outputVideo.absolutePath}")

            onSuccess(outputVideo)

        } catch (e: Exception) {
            Log.e("PhotoBooth360", "Error aplicando reverse", e)
            onError(e.message ?: "Error aplicando reverse")
        }
    }
}