package com.jeda.processingengine.api.timeline

class TimelineRenderPlanner {

    fun buildPlan(
        timeline: Timeline,
        frameRate: Int = 30
    ): TimelineRenderPlan {

        val frames = mutableListOf<TimelineFrame>()

        var outputFrameIndex = 0
        var outputTimeUs = 0L

        val frameDurationUs = 1_000_000L / frameRate

        timeline.clips.forEach { clip ->

            val clipDurationMs =
                kotlin.math.abs(clip.endMs - clip.startMs)

            val outputDurationMs =
                (clipDurationMs / clip.speed).toLong()

            val totalFrames =
                ((outputDurationMs * frameRate) / 1000L).toInt()

            for (i in 0 until totalFrames) {

                val progress =
                    if (totalFrames <= 1) 0f
                    else i.toFloat() / (totalFrames - 1).toFloat()

                val sourceMs =
                    when (clip.direction) {
                        TimelineDirection.FORWARD -> {
                            clip.startMs + ((clip.endMs - clip.startMs) * progress).toLong()
                        }

                        TimelineDirection.REVERSE -> {
                            clip.endMs + ((clip.startMs - clip.endMs) * progress).toLong()
                        }
                    }

                frames.add(
                    TimelineFrame(
                        outputFrameIndex = outputFrameIndex,
                        outputTimeUs = outputTimeUs,
                        sourceTimeUs = sourceMs * 1000L
                    )
                )

                outputFrameIndex++
                outputTimeUs += frameDurationUs
            }
        }

        return TimelineRenderPlan(
            frames = frames,
            frameRate = frameRate,
            durationUs = outputTimeUs
        )
    }
}