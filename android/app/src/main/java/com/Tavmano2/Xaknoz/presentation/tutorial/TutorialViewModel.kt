package com.Tavmano2.Xaknoz.presentation.tutorial

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TutorialViewModel : ViewModel() {

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    fun next() {
        if (_step.value < LAST_STEP) _step.value = _step.value + 1
    }

    fun back() {
        if (_step.value > 0) _step.value = _step.value - 1
    }

    fun reset() {
        _step.value = 0
    }

    companion object {
        const val LAST_STEP = 3
    }
}
