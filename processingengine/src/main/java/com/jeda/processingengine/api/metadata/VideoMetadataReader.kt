package com.jeda.processingengine.api.metadata

import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File

class VideoMetadataReader {

    fun read(videoFile: File): VideoMetadata {
        val extractor = MediaExtractor()

        try {
            extractor.setDataSource(videoFile.absolutePath)

            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue

                if (mime.startsWith("video/")) {
                    val width = format.getInteger(MediaFormat.KEY_WIDTH)
                    val height = format.getInteger(MediaFormat.KEY_HEIGHT)

                    val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                        format.getLong(MediaFormat.KEY_DURATION)
                    } else {
                        0L
                    }

                    val frameRate = if (format.containsKey(MediaFormat.KEY_FRAME_RATE)) {
                        format.getInteger(MediaFormat.KEY_FRAME_RATE)
                    } else {
                        30
                    }

                    val bitRate = if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                        format.getInteger(MediaFormat.KEY_BIT_RATE)
                    } else {
                        0
                    }

                    val rotation = if (format.containsKey(MediaFormat.KEY_ROTATION)) {
                        format.getInteger(MediaFormat.KEY_ROTATION)
                    } else {
                        0
                    }

                    return VideoMetadata(
                        width = width,
                        height = height,
                        rotation = rotation,
                        durationMs = durationUs / 1000L,
                        durationUs = durationUs,
                        frameRate = frameRate,
                        bitRate = bitRate,
                        mimeType = mime
                    )
                }
            }

            throw IllegalArgumentException("No se encontró pista de video")

        } finally {
            extractor.release()
        }
    }
}