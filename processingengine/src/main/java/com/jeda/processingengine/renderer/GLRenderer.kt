package com.jeda.processingengine.renderer

import android.opengl.GLES20

class GLRenderer(
    private val config: RendererConfig
) {
    private lateinit var oesRenderer: TextureRenderer
    private lateinit var texture2DRenderer: TextureRenderer
    private lateinit var overlayRenderer: OverlayRenderer

    fun init() {
        oesRenderer = TextureRenderer(externalOes = true)
        oesRenderer.init()

        texture2DRenderer = TextureRenderer(externalOes = false)
        texture2DRenderer.init()

        overlayRenderer = OverlayRenderer()
        overlayRenderer.init()
    }

    fun renderFrame(
        frameTexture: FrameTexture,
        overlayTextureId: Int? = null,
        textureMatrix: FloatArray = MatrixUtil.identity()
    ) {
        GLES20.glViewport(0, 0, config.width, config.height)
        GLES20.glClearColor(config.clearRed, config.clearGreen, config.clearBlue, config.clearAlpha)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        if (frameTexture.isExternalOes) {
            oesRenderer.draw(frameTexture.textureId, textureMatrix)
        } else {
            texture2DRenderer.draw(frameTexture.textureId, textureMatrix)
        }

        overlayTextureId?.let { overlayRenderer.drawOverlay(it) }
    }

    fun release() {
        if (::oesRenderer.isInitialized) oesRenderer.release()
        if (::texture2DRenderer.isInitialized) texture2DRenderer.release()
        if (::overlayRenderer.isInitialized) overlayRenderer.release()
    }
}
