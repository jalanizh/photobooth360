package com.jeda.processingengine.opengl

import android.graphics.SurfaceTexture
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.view.Surface
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class CodecDecoderSurface(
    private val width: Int,
    private val height: Int
) : SurfaceTexture.OnFrameAvailableListener {

    val textureId: Int = createExternalTexture()
    val surfaceTexture: SurfaceTexture = SurfaceTexture(textureId)
    val surface: Surface

    private var frameAvailableLatch = CountDownLatch(1)

    init {
        surfaceTexture.setDefaultBufferSize(width, height)
        surfaceTexture.setOnFrameAvailableListener(this)
        surface = Surface(surfaceTexture)
    }

    override fun onFrameAvailable(surfaceTexture: SurfaceTexture?) {
        frameAvailableLatch.countDown()
    }

    fun awaitNewFrame(timeoutMs: Long = 5000L): Boolean {
        val available = frameAvailableLatch.await(timeoutMs, TimeUnit.MILLISECONDS)
        if (available) {
            frameAvailableLatch = CountDownLatch(1)
            surfaceTexture.updateTexImage()
        }
        return available
    }

    fun getTransformMatrix(matrix: FloatArray) {
        surfaceTexture.getTransformMatrix(matrix)
    }

    fun release() {
        surface.release()
        surfaceTexture.release()
        GLES20.glDeleteTextures(1, intArrayOf(textureId), 0)
    }

    private fun createExternalTexture(): Int {
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        val id = textures[0]

        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, id)
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_MIN_FILTER,
            GLES20.GL_LINEAR
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_MAG_FILTER,
            GLES20.GL_LINEAR
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_WRAP_S,
            GLES20.GL_CLAMP_TO_EDGE
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            GLES20.GL_TEXTURE_WRAP_T,
            GLES20.GL_CLAMP_TO_EDGE
        )

        return id
    }
}
