package com.jeda.processingengine.core

enum class VideoEngineStage {
    IDLE,
    READING_METADATA,
    PREPARING_PIPELINE,
    APPLYING_TIMING,
    APPLYING_REVERSE,
    APPLYING_BOOMERANG,
    APPLYING_OVERLAY,
    APPLYING_MUSIC,
    EXPORTING,
    COMPLETED,
    ERROR
}
