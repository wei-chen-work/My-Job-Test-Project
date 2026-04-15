package com.wayne.common.record

data class RecordNavigationState(
    val isStarting: Boolean = false,
    val isRunning: Boolean = false,
    val currentLocusId: String? = null
) {
    val isBusyRecording: Boolean
        get() = isStarting || isRunning
}