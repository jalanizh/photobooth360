package com.jeda.processingengine.opengl

import android.opengl.GLES20

object GlUtil {
    fun checkGlError(operation: String) {
        val error = GLES20.glGetError()
        if (error != GLES20.GL_NO_ERROR) {
            throw IllegalStateException("$operation: GL error 0x${Integer.toHexString(error)}")
        }
    }
}
