package com.jeda.processingengine.decoder

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import java.io.File

/**
 * CPU frame extractor used as a compatibility fallback for reverse rendering.
 *
 * The production path should use decoder surface + GPU frames. This fallback is
 * intentionally isolated so it can be replaced without touching the public API.
 */
class FrameExtractor {
    fun extractFrames(
        videoFile: File,
        frameIntervalMs: Long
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
                    timeMs * 1000L,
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
