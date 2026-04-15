package com.wayne.ui_location.ui.record

data class RecordUiState(
    val licensePlate: String = "",
    val formattedTime: String = ZERO_TIME,
    val isStarting: Boolean = false,
    val isRunning: Boolean = false,
    val currentLocusId: String? = null
) {
    companion object {
        const val ZERO_TIME = "00:00:00.000"
    }
}