package com.wayne.domain.repository

import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun getAvailableSensors(): List<SensorDescriptor>

    fun observeSensor(sensorType: Int, samplingPeriodUs: Int = 200_000): Flow<SensorReading>
}