package com.jeda.processingengine.renderer

import android.opengl.GLES20

class ShaderProgram(
    vertexShaderSource: String,
    fragmentShaderSource: String
) {
    val programId: Int

    init {
        val vertexShader = ShaderCompiler.compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderSource)
        val fragmentShader = ShaderCompiler.compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderSource)
        programId = GLES20.glCreateProgram()
        if (programId == 0) throw RenderException("No se pudo crear programa OpenGL")
        GLES20.glAttachShader(programId, vertexShader)
        GLES20.glAttachShader(programId, fragmentShader)
        GLES20.glLinkProgram(programId)
        val linked = IntArray(1)
        GLES20.glGetProgramiv(programId, GLES20.GL_LINK_STATUS, linked, 0)
        GLES20.glDeleteShader(vertexShader)
        GLES20.glDeleteShader(fragmentShader)
        if (linked[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(programId)
            GLES20.glDeleteProgram(programId)
            throw RenderException("Error enlazando programa OpenGL: $log")
        }
    }

    fun use() = GLES20.glUseProgram(programId)
    fun getAttrib(name: String): Int = GLES20.glGetAttribLocation(programId, name)
    fun getUniform(name: String): Int = GLES20.glGetUniformLocation(programId, name)
    fun release() = GLES20.glDeleteProgram(programId)
}
