package com.jeda.processingengine.api

/**
 * Output profiles exposed to the app layer.
 *
 * The engine still allows custom values through [VideoEngineConfig], but these
 * profiles cover the most common booth workflows.
 */
enum class ProcessingQuality(
    val width: Int,
    val height: Int,
    val frameRate: Int,
    val bitRate: Int
) {
    HD_720P(
        width = 720,
        height = 1280,
        frameRate = 30,
        bitRate = 6_000_000
    ),

    FHD_1080P(
        width = 1080,
        height = 1920,
        frameRate = 30,
        bitRate = 12_000_000
    ),

    FHD_1080P_HIGH(
        width = 1080,
        height = 1920,
        frameRate = 30,
        bitRate = 18_000_000
    )
}
