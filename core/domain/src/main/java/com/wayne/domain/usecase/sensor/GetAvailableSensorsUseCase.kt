package com.wayne.domain.usecase.sensor

import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.repository.SensorRepository
import javax.inject.Inject

class GetAvailableSensorsUseCase @Inject constructor(
    private val sensorRepository: SensorRepository
) {
    operator fun invoke(): List<SensorDescriptor> = sensorRepository.getAvailableSensors()
}