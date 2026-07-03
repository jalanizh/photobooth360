package com.jeda.processingengine.pipeline

import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File

class TimelineCodecFrameReader {

    fun findVideoTrack(
        extractor: MediaExtractor
    ): Int {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME)

            if (mime != null && mime.startsWith("video/")) {
                return i
            }
        }

        throw IllegalArgumentException("No se encontró pista de video")
    }

    fun getVideoFormat(
        inputFile: File
    ): MediaFormat {
        val extractor = MediaExtractor()

        return try {
            extractor.setDataSource(inputFile.absolutePath)

            val trackIndex = findVideoTrack(extractor)

            extractor.getTrackFormat(trackIndex)

        } finally {
            extractor.release()
        }
    }
}