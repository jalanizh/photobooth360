package com.jeda.processingengine.encoder

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class BitmapFrameRenderer(
    private val brightness: Float = 0.04f,
    private val contrast: Float = 1.15f,
    private val saturation: Float = 1.22f,
    private val warmth: Float = -0.015f
) {
    private var program = 0
    private var textureId = 0

    private lateinit var vertexBuffer: FloatBuffer
    private lateinit var textureBuffer: FloatBuffer

    private var positionHandle = 0
    private var textureHandle = 0
    private var samplerHandle = 0

    private var brightnessHandle = 0
    private var contrastHandle = 0
    private var saturationHandle = 0
    private var warmthHandle = 0

    private val vertexCoords = floatArrayOf(
        -1f, -1f,
        1f, -1f,
        -1f, 1f,
        1f, 1f
    )

    private val textureCoords = floatArrayOf(
        0f, 1f,
        1f, 1f,
        0f, 0f,
        1f, 0f
    )

    fun init() {
        vertexBuffer = ByteBuffer
            .allocateDirect(vertexCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertexCoords)
            .apply { position(0) }

        textureBuffer = ByteBuffer
            .allocateDirect(textureCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(textureCoords)
            .apply { position(0) }

        program = createProgram(
            VERTEX_SHADER,
            FRAGMENT_SHADER
        )

        positionHandle = GLES20.glGetAttribLocation(
            program,
            "aPosition"
        )

        textureHandle = GLES20.glGetAttribLocation(
            program,
            "aTexCoord"
        )

        samplerHandle = GLES20.glGetUniformLocation(
            program,
            "uTexture"
        )

        brightnessHandle = GLES20.glGetUniformLocation(
            program,
            "uBrightness"
        )

        contrastHandle = GLES20.glGetUniformLocation(
            program,
            "uContrast"
        )

        saturationHandle = GLES20.glGetUniformLocation(
            program,
            "uSaturation"
        )

        warmthHandle = GLES20.glGetUniformLocation(
            program,
            "uWarmth"
        )

        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)

        textureId = textures[0]

        GLES20.glBindTexture(
            GLES20.GL_TEXTURE_2D,
            textureId
        )

        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D,
            GLES20.GL_TEXTURE_MIN_FILTER,
            GLES20.GL_LINEAR
        )

        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D,
            GLES20.GL_TEXTURE_MAG_FILTER,
            GLES20.GL_LINEAR
        )

        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D,
            GLES20.GL_TEXTURE_WRAP_S,
            GLES20.GL_CLAMP_TO_EDGE
        )

        GLES20.glTexParameteri(
            GLES20.GL_TEXTURE_2D,
            GLES20.GL_TEXTURE_WRAP_T,
            GLES20.GL_CLAMP_TO_EDGE
        )

        GLES20.glBindTexture(
            GLES20.GL_TEXTURE_2D,
            0
        )
    }

    fun draw(
        bitmap: Bitmap,
        width: Int,
        height: Int
    ) {
        GLES20.glViewport(
            0,
            0,
            width,
            height
        )

        GLES20.glClearColor(
            0f,
            0f,
            0f,
            1f
        )

        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT
        )

        GLES20.glUseProgram(program)

        GLES20.glActiveTexture(
            GLES20.GL_TEXTURE0
        )

        GLES20.glBindTexture(
            GLES20.GL_TEXTURE_2D,
            textureId
        )

        GLUtils.texImage2D(
            GLES20.GL_TEXTURE_2D,
            0,
            bitmap,
            0
        )

        vertexBuffer.position(0)
        textureBuffer.position(0)

        GLES20.glEnableVertexAttribArray(
            positionHandle
        )

        GLES20.glVertexAttribPointer(
            positionHandle,
            2,
            GLES20.GL_FLOAT,
            false,
            0,
            vertexBuffer
        )

        GLES20.glEnableVertexAttribArray(
            textureHandle
        )

        GLES20.glVertexAttribPointer(
            textureHandle,
            2,
            GLES20.GL_FLOAT,
            false,
            0,
            textureBuffer
        )

        GLES20.glUniform1i(
            samplerHandle,
            0
        )

        GLES20.glUniform1f(
            brightnessHandle,
            brightness
        )

        GLES20.glUniform1f(
            contrastHandle,
            contrast
        )

        GLES20.glUniform1f(
            saturationHandle,
            saturation
        )

        GLES20.glUniform1f(
            warmthHandle,
            warmth
        )

        GLES20.glDrawArrays(
            GLES20.GL_TRIANGLE_STRIP,
            0,
            4
        )

        GLES20.glDisableVertexAttribArray(
            positionHandle
        )

        GLES20.glDisableVertexAttribArray(
            textureHandle
        )

        GLES20.glBindTexture(
            GLES20.GL_TEXTURE_2D,
            0
        )
    }

    fun release() {
        if (textureId != 0) {
            GLES20.glDeleteTextures(
                1,
                intArrayOf(textureId),
                0
            )

            textureId = 0
        }

        if (program != 0) {
            GLES20.glDeleteProgram(program)
            program = 0
        }
    }

    private fun createProgram(
        vertexShaderCode: String,
        fragmentShaderCode: String
    ): Int {
        val vertexShader = loadShader(
            GLES20.GL_VERTEX_SHADER,
            vertexShaderCode
        )

        val fragmentShader = loadShader(
            GLES20.GL_FRAGMENT_SHADER,
            fragmentShaderCode
        )

        val result = GLES20.glCreateProgram()

        GLES20.glAttachShader(
            result,
            vertexShader
        )

        GLES20.glAttachShader(
            result,
            fragmentShader
        )

        GLES20.glLinkProgram(result)

        GLES20.glDeleteShader(vertexShader)
        GLES20.glDeleteShader(fragmentShader)

        return result
    }

    private fun loadShader(
        type: Int,
        shaderCode: String
    ): Int {
        val shader = GLES20.glCreateShader(type)

        GLES20.glShaderSource(
            shader,
            shaderCode
        )

        GLES20.glCompileShader(shader)

        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 aPosition;
            attribute vec2 aTexCoord;

            varying vec2 vTexCoord;

            void main() {
                gl_Position = aPosition;
                vTexCoord = aTexCoord;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;

            varying vec2 vTexCoord;

            uniform sampler2D uTexture;
            uniform float uBrightness;
            uniform float uContrast;
            uniform float uSaturation;
            uniform float uWarmth;

            void main() {
                vec4 source = texture2D(
                    uTexture,
                    vTexCoord
                );

                vec3 color = source.rgb;

                // Brillo
                color += vec3(uBrightness);

                // Contraste
                color = (
                    color - vec3(0.5)
                ) * uContrast + vec3(0.5);

                // Saturación
                float luminance = dot(
                    color,
                    vec3(
                        0.2126,
                        0.7152,
                        0.0722
                    )
                );

                color = mix(
                    vec3(luminance),
                    color,
                    uSaturation
                );

                // Temperatura:
                // positivo = más cálido
                // negativo = más frío
                color.r += uWarmth;
                color.b -= uWarmth;

                color = clamp(
                    color,
                    0.0,
                    1.0
                );

                gl_FragColor = vec4(
                    color,
                    source.a
                );
            }
        """
    }
}