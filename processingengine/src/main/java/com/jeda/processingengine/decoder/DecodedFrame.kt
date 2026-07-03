package com.jeda.processingengine.decoder

data class DecodedFrame(
    val presentationTimeUs: Long,
    val endOfStream: Boolean = false
)
