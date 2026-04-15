package com.wayne.ui_bluetooth.model

data class ScannedDeviceUiModel(
    val name: String,
    val address: String,
    val deviceTypeText: String,
    val bondStateText: String,
    val rssiText: String?,
)