package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.jeda.processingengine.api.timeline.TimelineFrame
import java.io.File

class TimelineFrameReader {

    fun readFrame(
        inputFile: File,
        frame: TimelineFrame
    ): Bitmap? {
        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(inputFile.absolutePath)

            retriever.getFrameAtTime(
                frame.sourceTimeUs,
                MediaMetadataRetriever.OPTION_CLOSEST
            )

        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    fun readFrames(
        inputFile: File,
        frames: List<TimelineFrame>,
        onFrameRead: (TimelineFrame, Bitmap) -> Unit,
        onProgress: (Float) -> Unit
    ) {
        val retriever = MediaMetadataRetriever()

        try {
            retriever.setDataSource(inputFile.absolutePath)

            frames.forEachIndexed { index, frame ->

                val bitmap = retriever.getFrameAtTime(
                    frame.sourceTimeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST
                )

                if (bitmap != null) {
                    onFrameRead(frame, bitmap)
                }

                onProgress(
                    (index + 1).toFloat() / frames.size.toFloat()
                )
            }

        } finally {
            retriever.release()
        }
    }
}