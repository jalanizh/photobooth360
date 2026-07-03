package com.jeda.processingengine.pipeline

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaMuxer

object SafeCodecRelease {

    fun stopAndRelease(codec: MediaCodec?) {
        if (codec == null) return
        try { codec.stop() } catch (_: Exception) {}
        try { codec.release() } catch (_: Exception) {}
    }

    fun releaseExtractor(extractor: MediaExtractor?) {
        if (extractor == null) return
        try { extractor.release() } catch (_: Exception) {}
    }

    fun stopAndReleaseMuxer(muxer: MediaMuxer?, started: Boolean) {
        if (muxer == null) return
        if (started) {
            try { muxer.stop() } catch (_: Exception) {}
        }
        try { muxer.release() } catch (_: Exception) {}
    }
}
