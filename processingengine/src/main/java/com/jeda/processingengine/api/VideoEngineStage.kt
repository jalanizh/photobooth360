package com.jeda.processingengine.api

/** Public stage names for UI progress. */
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
    ERROR;

    internal fun toCore(): com.jeda.processingengine.core.VideoEngineStage {
        return com.jeda.processingengine.core.VideoEngineStage.valueOf(name)
    }

    companion object {
        internal fun fromCore(stage: com.jeda.processingengine.core.VideoEngineStage): VideoEngineStage {
            return valueOf(stage.name)
        }
    }
}
