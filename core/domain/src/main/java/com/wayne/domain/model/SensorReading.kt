package com.wayne.domain.model

data class SensorReading(
    val sensorType: Int,
    val values: List<Float>,
    val accuracy: Int,
    val timestampNanos: Long
)
