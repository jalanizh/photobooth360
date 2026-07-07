package com.jeda.processingengine.api.timeline

object TimelineTemplate {

    fun classicBoomerang(
        originalDurationMs: Long
    ): Timeline {
        return Timeline(
            clips = listOf(
                TimelineClip(
                    startMs = 0,
                    endMs = originalDurationMs,
                    speed = 1f,
                    direction = TimelineDirection.FORWARD
                ),
                TimelineClip(
                    startMs = originalDurationMs,
                    endMs = 0,
                    speed = 1f,
                    direction = TimelineDirection.REVERSE
                )
            )
        )
    }

    fun touchPixStyle(
        originalDurationMs: Long
    ): Timeline {
        val maxDuration = originalDurationMs.coerceAtMost(4_000L)

        return Timeline(
            clips = listOf(
                TimelineClip(
                    startMs = 0,
                    endMs = maxDuration,
                    speed = 1f,
                    direction = TimelineDirection.FORWARD
                ),
                TimelineClip(
                    startMs = 0,
                    endMs = maxDuration,
                    speed = 0.5f,
                    direction = TimelineDirection.FORWARD
                ),
                TimelineClip(
                    startMs = maxDuration,
                    endMs = 0,
                    speed = 0.5f,
                    direction = TimelineDirection.REVERSE
                ),
                TimelineClip(
                    startMs = maxDuration,
                    endMs = 0,
                    speed = 1f,
                    direction = TimelineDirection.REVERSE
                )
            )
        )
    }
    /*
    fun touchPixStyle(
        originalDurationMs: Long
    ): Timeline {
        return Timeline(
            clips = listOf(
                // 1. Normal
                TimelineClip(
                    startMs = 0,
                    endMs = originalDurationMs,
                    speed = 1f,
                    direction = TimelineDirection.FORWARD
                ),

                // 2. Cámara lenta
                TimelineClip(
                    startMs = 0,
                    endMs = originalDurationMs,
                    speed = 0.5f,
                    direction = TimelineDirection.FORWARD
                ),

                // 3. Reversa con cámara lenta
                TimelineClip(
                    startMs = originalDurationMs,
                    endMs = 0,
                    speed = 0.5f,
                    direction = TimelineDirection.REVERSE
                ),

                // 4. Reversa normal
                TimelineClip(
                    startMs = originalDurationMs,
                    endMs = 0,
                    speed = 1f,
                    direction = TimelineDirection.REVERSE
                )
            )
        )
    }
*/
    fun slowReverse(
        originalDurationMs: Long
    ): Timeline {
        return Timeline(
            clips = listOf(
                TimelineClip(
                    startMs = 0,
                    endMs = originalDurationMs,
                    speed = 0.5f,
                    direction = TimelineDirection.FORWARD
                ),
                TimelineClip(
                    startMs = originalDurationMs,
                    endMs = 0,
                    speed = 0.5f,
                    direction = TimelineDirection.REVERSE
                )
            )
        )
    }
}