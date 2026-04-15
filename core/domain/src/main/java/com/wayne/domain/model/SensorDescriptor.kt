package com.wayne.domain.model

data class SensorDescriptor(
    val type: Int,
    val typeName: String,
    val name: String,
    val vendor: String,
    val version: Int,
    val powerMah: Float,
    val resolution: Float,
    val maximumRange: Float,
    val minDelayMicros: Int,
    val isWakeUpSensor: Boolean,
    val reportingMode: String,
    val stringType: String
)