package com.wayne.ui_location.model

data class LocusListUiModel(
    val locusId: String,
    val licensePlate: String,
    val startTimeText: String,
    val endTimeText: String,
    val statusText: String,
    val countText: String,
    val isInProgress: Boolean = false,
    val isShowEnabled: Boolean = true
)