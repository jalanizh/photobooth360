package com.jeda.processingengine.renderer

import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLUtils
import java.io.File

class TextureLoader {
    fun loadTextureFromFile(path: String): Int {
        val file = File(path)
        if (!file.exists()) throw RenderException("No existe la imagen: $path")

        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: throw RenderException("No se pudo decodificar imagen: $path")

        val textureId = GLUtil.createTexture2D()
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0)
        bitmap.recycle()
        return textureId
    }
}
