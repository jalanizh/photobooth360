package com.jeda.processingengine.pipeline

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect

class TimelineFrameComposer {

    fun compose(
        frame: Bitmap,
        overlay: Bitmap?,
        width: Int,
        height: Int
    ): Bitmap {
        val output = Bitmap.createBitmap(
            width,
            height,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(output)

        canvas.drawBitmap(
            frame,
            null,
            Rect(0, 0, width, height),
            null
        )

        if (overlay != null && !overlay.isRecycled) {
            canvas.drawBitmap(
                overlay,
                null,
                Rect(0, 0, width, height),
                null
            )
        }

        return output
    }
}
