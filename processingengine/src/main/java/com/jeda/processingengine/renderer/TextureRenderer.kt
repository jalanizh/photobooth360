package com.jeda.processingengine.renderer

import android.opengl.GLES20

class TextureRenderer(
    private val externalOes: Boolean = false
) {
    private val vertexBuffer = VertexBuffer.fullScreenQuad()
    private val textureBuffer = TextureBuffer.normal()
    private lateinit var program: ShaderProgram

    private var positionHandle = 0
    private var texCoordHandle = 0
    private var textureHandle = 0
    private var matrixHandle = 0

    fun init() {
        program = ShaderProgram(
            vertexShaderSource = VERTEX_SHADER,
            fragmentShaderSource = if (externalOes) FRAGMENT_SHADER_OES else FRAGMENT_SHADER_2D
        )
        positionHandle = program.getAttrib("aPosition")
        texCoordHandle = program.getAttrib("aTexCoord")
        textureHandle = program.getUniform("uTexture")
        matrixHandle = program.getUniform("uTexMatrix")
    }

    fun draw(textureId: Int, textureMatrix: FloatArray = MatrixUtil.identity()) {
        program.use()

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer.buffer)

        GLES20.glEnableVertexAttribArray(texCoordHandle)
        GLES20.glVertexAttribPointer(texCoordHandle, 2, GLES20.GL_FLOAT, false, 0, textureBuffer.buffer)

        val target = if (externalOes) GLUtil.GL_TEXTURE_EXTERNAL_OES else GLES20.GL_TEXTURE_2D
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(target, textureId)
        GLES20.glUniform1i(textureHandle, 0)
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, textureMatrix, 0)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        GLES20.glBindTexture(target, 0)
        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(texCoordHandle)
        GLUtil.checkGlError("TextureRenderer.draw")
    }

    fun release() {
        if (::program.isInitialized) program.release()
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 aPosition;
            attribute vec2 aTexCoord;
            varying vec2 vTexCoord;
            uniform mat4 uTexMatrix;

            void main() {
                gl_Position = aPosition;
                vTexCoord = (uTexMatrix * vec4(aTexCoord, 0.0, 1.0)).xy;
            }
        """

        private const val FRAGMENT_SHADER_2D = """
            precision mediump float;
            varying vec2 vTexCoord;
            uniform sampler2D uTexture;

            void main() {
                gl_FragColor = texture2D(uTexture, vTexCoord);
            }
        """

        private const val FRAGMENT_SHADER_OES = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 vTexCoord;
            uniform samplerExternalOES uTexture;

            void main() {
                gl_FragColor = texture2D(uTexture, vTexCoord);
            }
        """
    }
}
