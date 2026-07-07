package com.jeda.processingengine.api.timeline

import com.jeda.processingengine.util.EngineLogger
import android.util.Log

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
                EngineLogger.d(
                    "Clip -> start=${clip.startMs}, end=${clip.endMs}, speed=${clip.speed}, direction=${clip.direction}, outputMs=$outputDurationMs, frames=$totalFrames"
                )
                Log.e(
                    "JEDA_TIMELINE",
                    "speed=${clip.speed} direction=${clip.direction} frames=$totalFrames"
                )
            }
        }
        Log.e("JEDA_TIMELINE", "===================================")
        Log.e("JEDA_TIMELINE", "Clips: ${timeline.clips.size}")
        Log.e("JEDA_TIMELINE", "Frames: ${frames.size}")
        Log.e("JEDA_TIMELINE", "DurationUs: $outputTimeUs")
        Log.e("JEDA_TIMELINE", "===================================")
        EngineLogger.d("Timeline clips = ${timeline.clips.size}")
        EngineLogger.d("Timeline frames = ${frames.size}")
        EngineLogger.d("Timeline durationUs = $outputTimeUs")
        return TimelineRenderPlan(
            frames = frames,
            frameRate = frameRate,
            durationUs = outputTimeUs
        )
    }
}