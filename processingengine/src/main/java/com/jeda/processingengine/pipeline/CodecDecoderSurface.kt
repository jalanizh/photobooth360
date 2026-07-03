package com.jeda.processingengine.pipeline

import android.graphics.SurfaceTexture
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.view.Surface

class CodecDecoderSurface {

    val textureId: Int
    val surfaceTexture: SurfaceTexture
    val surface: Surface

    init {
        textureId = createExternalTexture()

        surfaceTexture = SurfaceTexture(textureId).apply {
            setDefaultBufferSize(1080, 1920)
        }

        surface = Surface(surfaceTexture)
    }

    fun awaitFrame() {
        surfaceTexture.updateTexImage()
    }

    fun release() {
        surface.release()
        surfaceTexture.release()

        GLES20.glDeleteTextures(
            1,
            intArrayOf(textureId),
            0
        )
    }

    private fun createExternalTexture(): Int {
        val textures = IntArray(1)

        GLES20.glGenTextures(
            1,
            textures,
            0
        )

        GLES20.glBindTexture(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
            textures[0]
        )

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

        return textures[0]
    }
}
