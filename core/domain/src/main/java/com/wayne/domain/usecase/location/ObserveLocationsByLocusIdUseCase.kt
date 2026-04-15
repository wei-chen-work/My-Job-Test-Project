package com.wayne.domain.usecase.location

import com.wayne.domain.model.LocationPoint
import com.wayne.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLocationsByLocusIdUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(locusId: String): Flow<List<LocationPoint>> {
        return locationRepository.observeLocationsByLocusId(locusId)
    }
}