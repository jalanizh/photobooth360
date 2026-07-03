package com.jeda.processingengine.extractor

data class VideoInfo(
    val trackIndex: Int,
    val width: Int,
    val height: Int,
    val rotationDegrees: Int,
    val durationUs: Long,
    val frameRate: Int,
    val mimeType: String
)
