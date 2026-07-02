package com.jeda.photobooth360.features.recording.data

import kotlinx.coroutines.delay

class CountdownManager {

    suspend fun startCountdown(

        seconds: Int = 3,

        onTick: (Int) -> Unit,

        onFinish: () -> Unit

    ) {

        for (i in seconds downTo 1) {

            onTick(i)

            delay(1000)

        }

        onFinish()

    }

}