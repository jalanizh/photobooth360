package com.jeda.processingengine.extractor

data class AudioInfo(
    val trackIndex: Int,
    val durationUs: Long,
    val channelCount: Int,
    val sampleRate: Int,
    val mimeType: String
)
