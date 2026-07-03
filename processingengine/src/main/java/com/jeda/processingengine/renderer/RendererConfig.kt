package com.jeda.processingengine.renderer

data class RendererConfig(
    val width: Int,
    val height: Int,
    val clearRed: Float = 0f,
    val clearGreen: Float = 0f,
    val clearBlue: Float = 0f,
    val clearAlpha: Float = 1f
)
