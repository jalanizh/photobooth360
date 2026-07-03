package com.jeda.processingengine.renderer

data class FrameTexture(
    val textureId: Int,
    val width: Int,
    val height: Int,
    val isExternalOes: Boolean = false,
    val presentationTimeNs: Long = 0L
)
