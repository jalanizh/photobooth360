package com.jeda.processingengine.renderer

import android.opengl.Matrix

object MatrixUtil {
    fun identity(): FloatArray = FloatArray(16).also { Matrix.setIdentityM(it, 0) }

    fun rotateDegrees(degrees: Float): FloatArray =
        identity().also { Matrix.rotateM(it, 0, degrees, 0f, 0f, 1f) }

    fun flipHorizontal(): FloatArray =
        identity().also { Matrix.scaleM(it, 0, -1f, 1f, 1f) }

    fun flipVertical(): FloatArray =
        identity().also { Matrix.scaleM(it, 0, 1f, -1f, 1f) }
}
