package com.jeda.processingengine.decoder

class DecoderException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)
