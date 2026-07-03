package com.jeda.processingengine.decoder

enum class DecoderState {
    IDLE,
    PREPARED,
    DECODING,
    COMPLETED,
    ERROR,
    RELEASED
}
