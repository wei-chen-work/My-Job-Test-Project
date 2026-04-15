package com.wayne.data.repository

import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import com.wayne.domain.repository.SensorRepository
import com.wayne.sensor.controller.SensorController
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val sensorController: SensorController
) : SensorRepository {

    override fun getAvailableSensors(): List<SensorDescriptor> {
        return sensorController.getAvailableSensors()
    }

    override fun observeSensor(sensorType: Int, samplingPeriodUs: Int): Flow<SensorReading> {
        return sensorController.observeSensor(sensorType, samplingPeriodUs)
    }
}