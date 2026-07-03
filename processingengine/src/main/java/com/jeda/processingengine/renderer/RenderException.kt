package com.jeda.processingengine.renderer

class RenderException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)
