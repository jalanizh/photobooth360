package com.jeda.photobooth360.features.processing.engine

import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File

class VideoTrackReader {

    fun readVideoInfo(videoFile: File): VideoInfo {
        val extractor = MediaExtractor()

        try {
            extractor.setDataSource(videoFile.absolutePath)

            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue

                if (mime.startsWith("video/")) {
                    val width = format.getInteger(MediaFormat.KEY_WIDTH)
                    val height = format.getInteger(MediaFormat.KEY_HEIGHT)

                    val durationUs =
                        if (format.containsKey(MediaFormat.KEY_DURATION))
                            format.getLong(MediaFormat.KEY_DURATION)
                        else 0L

                    val frameRate =
                        if (format.containsKey(MediaFormat.KEY_FRAME_RATE))
                            format.getInteger(MediaFormat.KEY_FRAME_RATE)
                        else 30

                    return VideoInfo(
                        width = width,
                        height = height,
                        durationUs = durationUs,
                        frameRate = frameRate,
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