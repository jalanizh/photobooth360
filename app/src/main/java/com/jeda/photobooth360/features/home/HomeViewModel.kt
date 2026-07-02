package com.jeda.photobooth360.features.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {

    private val _title =
        MutableStateFlow("PhotoBooth360")

    val title =
        _title.asStateFlow()

}