package com.wayne.domain.usecase.location

import com.wayne.domain.model.LocationPoint
import com.wayne.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLocationUpdatesUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(intervalMillis: Long = 1000L): Flow<LocationPoint> {
        return locationRepository.observeLocationUpdates(intervalMillis)
    }
}