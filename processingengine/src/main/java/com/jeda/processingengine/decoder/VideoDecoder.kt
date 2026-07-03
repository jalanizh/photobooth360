package com.jeda.processingengine.decoder

import android.media.MediaExtractor
import android.media.MediaFormat
import android.view.Surface
import com.jeda.processingengine.util.EngineLogger
import java.io.File

/**
 * Decoder skeleton for the GPU pipeline.
 *
 * Current complete processing path uses Media3 + compatibility reverse fallback.
 * This class is included to keep the module structure ready for the full
 * decoder-surface renderer path.
 */
class VideoDecoder {
    private var state: DecoderState = DecoderState.IDLE

    fun prepare(
        inputFile: File,
        outputSurface: Surface,
        listener: VideoDecoderListener
    ) {
        try {
            val extractor = MediaExtractor()
            extractor.setDataSource(inputFile.absolutePath)

            var selectedTrack = -1
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/")) {
                    selectedTrack = i
                    break
                }
            }

            extractor.release()

            if (selectedTrack < 0) {
                throw DecoderException("No se encontró pista de video")
            }

            outputSurface.release()
            state = DecoderState.PREPARED
            listener.onPrepared()
        } catch (e: Exception) {
            state = DecoderState.ERROR
            EngineLogger.e("VideoDecoder prepare error", e)
            listener.onError(e)
        }
    }

    fun state(): DecoderState = state
}
