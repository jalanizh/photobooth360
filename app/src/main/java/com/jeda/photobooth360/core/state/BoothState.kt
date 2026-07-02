package com.jeda.photobooth360.core.state

sealed class BoothState {

    data object Idle : BoothState()

    data object Countdown : BoothState()

    data object Recording : BoothState()

    data object Processing : BoothState()

    data object Sharing : BoothState()

    data class Error(
        val message: String
    ) : BoothState()
}