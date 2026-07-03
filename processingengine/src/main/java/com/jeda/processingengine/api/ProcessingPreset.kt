package com.jeda.processingengine.api

/**
 * High-level presets for common 360 booth export styles.
 */
enum class ProcessingPreset {
    /** Original clip + overlay/music only. */
    BASIC,

    /** Slow motion + overlay/music. */
    SLOW_MOTION,

    /** Slow motion + reverse + overlay/music. */
    REVERSE,

    /** Normal + reverse sequence + overlay/music. */
    BOOMERANG
}
