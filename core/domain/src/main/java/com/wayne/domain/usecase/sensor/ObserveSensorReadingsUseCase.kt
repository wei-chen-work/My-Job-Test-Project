package com.wayne.domain.usecase.sensor

import com.wayne.domain.model.SensorReading
import com.wayne.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSensorReadingsUseCase @Inject constructor(
    private val sensorRepository: SensorRepository
) {
    operator fun invoke(sensorType: Int, samplingPeriodUs: Int = 200_000): Flow<SensorReading> {
        return sensorRepository.observeSensor(sensorType, samplingPeriodUs)
    }
}