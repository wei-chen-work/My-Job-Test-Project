package com.wayne.ui_location.model

import com.wayne.domain.model.LocusRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())

private fun Long.toDisplayTime(): String = formatter.format(Date(this))

fun LocusRecord.toUiModel(
    isRecording: Boolean,
    recordingLocusId: String?
): LocusListUiModel {
    val isCurrentRecording = isRecording && locusId == recordingLocusId

    return LocusListUiModel(
        locusId = locusId,
        licensePlate = licensePlate,
        startTimeText = startTime.toDisplayTime(),
        endTimeText = endTime?.toDisplayTime() ?: "軌跡錄製中",
        statusText = if (isCurrentRecording) "進行中" else "",
        countText = count.toString(),
        isInProgress = isCurrentRecording,
        isShowEnabled = !isRecording
    )
}