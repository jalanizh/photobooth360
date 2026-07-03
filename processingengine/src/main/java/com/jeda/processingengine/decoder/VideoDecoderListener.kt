package com.jeda.processingengine.decoder

interface VideoDecoderListener {
    fun onPrepared() {}
    fun onFrameAvailable(frame: DecodedFrame) {}
    fun onCompleted() {}
    fun onError(error: Throwable) {}
}
