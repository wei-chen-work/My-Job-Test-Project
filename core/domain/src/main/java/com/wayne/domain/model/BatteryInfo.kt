package com.wayne.domain.model

data class BatteryInfo(
    val levelPercent: Int,
    val scale: Int,
    val status: String,
    val health: String,
    val temperatureCelsius: Float?,
    val voltageMv: Int,
    val technology: String,
    val isCharging: Boolean,
    val chargingSource: String
)