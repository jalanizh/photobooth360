package com.jeda.processingengine.extractor

import android.media.MediaExtractor
import android.media.MediaFormat
import com.jeda.processingengine.util.MediaFormatUtil.intOrNull
import com.jeda.processingengine.util.MediaFormatUtil.longOrNull
import com.jeda.processingengine.util.MediaFormatUtil.stringOrNull
import java.io.File

class AudioTrackReader {
    fun readAudioInfo(audioFile: File): AudioInfo? {
        val extractor = MediaExtractor()

        try {
            extractor.setDataSource(audioFile.absolutePath)

            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.stringOrNull(MediaFormat.KEY_MIME) ?: continue

                if (!mime.startsWith("audio/")) continue

                return AudioInfo(
                    trackIndex = index,
                    durationUs = format.longOrNull(MediaFormat.KEY_DURATION) ?: 0L,
                    channelCount = format.intOrNull(MediaFormat.KEY_CHANNEL_COUNT) ?: 2,
                    sampleRate = format.intOrNull(MediaFormat.KEY_SAMPLE_RATE) ?: 44_100,
                    mimeType = mime
                )
            }

            return null
        } finally {
            extractor.release()
        }
    }
}
