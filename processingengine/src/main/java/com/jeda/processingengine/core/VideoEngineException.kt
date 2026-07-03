package com.jeda.processingengine.core

class VideoEngineException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)
