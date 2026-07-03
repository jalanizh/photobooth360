package com.jeda.processingengine.pipeline

import com.jeda.processingengine.api.timeline.Timeline
import com.jeda.processingengine.api.timeline.TimelineRenderPlanner

class TimelineFrameScheduler {

    fun buildRequests(
        timeline: Timeline,
        frameRate: Int
    ): List<TimelineFrameRequest> {
        val plan = TimelineRenderPlanner().buildPlan(
            timeline = timeline,
            frameRate = frameRate
        )

        return plan.frames.map { frame ->
            TimelineFrameRequest(
                outputFrameIndex = frame.outputFrameIndex,
                outputTimeUs = frame.outputTimeUs,
                sourceTimeUs = frame.sourceTimeUs
            )
        }
    }
}
