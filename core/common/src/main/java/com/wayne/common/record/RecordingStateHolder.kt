package com.wayne.common.record

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** 確認是否在記錄座標中，給 navigation 攔截*/
@Singleton
class RecordingStateHolder @Inject constructor() {

    private val _state = MutableStateFlow(RecordNavigationState())
    val state: StateFlow<RecordNavigationState> = _state.asStateFlow()

    fun onStartRequested() {
        _state.update {
            it.copy(
                isStarting = true,
                isRunning = false
            )
        }
    }

    fun onStartTimeoutOrFailed() {
        _state.update { RecordNavigationState() }
    }

    fun onRecordingStarted(locusId: String) {
        _state.update {
            it.copy(
                isStarting = false,
                isRunning = true,
                currentLocusId = locusId
            )
        }
    }

    fun onRecordingStopped() {
        _state.value = RecordNavigationState()
    }
}