package com.jeda.processingengine.extractor

import android.media.MediaExtractor
import android.media.MediaFormat
import com.jeda.processingengine.util.MediaFormatUtil.intOrNull
import com.jeda.processingengine.util.MediaFormatUtil.longOrNull
import com.jeda.processingengine.util.MediaFormatUtil.stringOrNull
import java.io.File

class VideoTrackReader {
    fun readVideoInfo(videoFile: File): VideoInfo {
        val extractor = MediaExtractor()

        try {
            extractor.setDataSource(videoFile.absolutePath)

            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.stringOrNull(MediaFormat.KEY_MIME) ?: continue

                if (!mime.startsWith("video/")) continue

                return VideoInfo(
                    trackIndex = index,
                    width = format.intOrNull(MediaFormat.KEY_WIDTH) ?: 0,
                    height = format.intOrNull(MediaFormat.KEY_HEIGHT) ?: 0,
                    rotationDegrees = format.intOrNull(MediaFormat.KEY_ROTATION) ?: 0,
                    durationUs = format.longOrNull(MediaFormat.KEY_DURATION) ?: 0L,
                    frameRate = format.intOrNull(MediaFormat.KEY_FRAME_RATE) ?: 30,
                    mimeType = mime
                )
            }

            throw IllegalArgumentException("No se encontró pista de video: ${videoFile.absolutePath}")
        } finally {
            extractor.release()
        }
    }
}
