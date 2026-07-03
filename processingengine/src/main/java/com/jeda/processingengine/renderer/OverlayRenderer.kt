package com.jeda.processingengine.renderer

import android.opengl.GLES20

class OverlayRenderer {
    private lateinit var textureRenderer: TextureRenderer

    fun init() {
        textureRenderer = TextureRenderer(externalOes = false)
        textureRenderer.init()
    }

    fun drawOverlay(textureId: Int) {
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        textureRenderer.draw(textureId)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    fun release() {
        if (::textureRenderer.isInitialized) textureRenderer.release()
    }
}
