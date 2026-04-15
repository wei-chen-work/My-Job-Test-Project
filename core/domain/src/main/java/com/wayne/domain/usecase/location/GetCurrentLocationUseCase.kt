package com.wayne.domain.usecase.location

import com.wayne.domain.model.LocationPoint
import com.wayne.domain.repository.LocationRepository
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): LocationPoint? = locationRepository.getCurrentLocation()
}