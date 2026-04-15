package com.wayne.sensor.controller

import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import kotlinx.coroutines.flow.Flow

interface SensorController {
    fun getAvailableSensors(): List<SensorDescriptor>

    fun observeSensor(sensorType: Int, samplingPeriodUs: Int = 200_000): Flow<SensorReading>
}
