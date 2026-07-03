package com.jeda.processingengine.pipeline

import android.graphics.SurfaceTexture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class SurfaceFrameAwaiter(
    private val surfaceTexture: SurfaceTexture
) : SurfaceTexture.OnFrameAvailableListener {

    @Volatile
    private var latch = CountDownLatch(1)

    init {
        surfaceTexture.setOnFrameAvailableListener(this)
    }

    override fun onFrameAvailable(surfaceTexture: SurfaceTexture?) {
        latch.countDown()
    }

    fun awaitFrame(timeoutMs: Long = 2_000L): Boolean {
        val completed = latch.await(timeoutMs, TimeUnit.MILLISECONDS)
        if (completed) {
            surfaceTexture.updateTexImage()
        }
        latch = CountDownLatch(1)
        return completed
    }
}
