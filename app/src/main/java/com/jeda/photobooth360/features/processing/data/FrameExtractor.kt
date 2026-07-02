package com.jeda.photobooth360.features.processing.data

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import java.io.File

class FrameExtractor {

    fun extractFrames(
        videoFile: File,
        frameIntervalMs: Long = 200L
    ): List<Bitmap> {

        val retriever = MediaMetadataRetriever()
        val frames = mutableListOf<Bitmap>()

        try {
            retriever.setDataSource(videoFile.absolutePath)

            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L

            var timeMs = 0L

            while (timeMs <= durationMs) {
                val bitmap = retriever.getFrameAtTime(
                    timeMs * 1000,
                    MediaMetadataRetriever.OPTION_CLOSEST
                )

                if (bitmap != null) {
                    frames.add(bitmap)
                }

                timeMs += frameIntervalMs
            }

        } finally {
            retriever.release()
        }

        return frames
    }
}