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

    fun touchPixStyle(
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
                    startMs = 0,
                    endMs = 2_000,
                    speed = 1f,
                    direction = TimelineDirection.FORWARD
                ),
                TimelineClip(
                    startMs = originalDurationMs,
                    endMs = originalDurationMs / 2,
                    speed = 1f,
                    direction = TimelineDirection.REVERSE
                ),
                TimelineClip(
                    startMs = originalDurationMs / 2,
                    endMs = 0,
                    speed = 0.5f,
                    direction = TimelineDirection.REVERSE
                )
            )
        )
    }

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