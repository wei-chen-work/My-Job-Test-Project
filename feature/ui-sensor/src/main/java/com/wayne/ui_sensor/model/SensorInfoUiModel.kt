package com.wayne.ui_sensor.model

sealed interface SensorInfoUiModel {
    val id: String
}

data class SensorSectionUiModel(
    override val id: String,
    val title: String
) : SensorInfoUiModel

data class SensorInfoCardUiModel(
    override val id: String,
    val title: String,
    val badgeText: String? = null,
    val valueText: String,
    val detailText: String
) : SensorInfoUiModel