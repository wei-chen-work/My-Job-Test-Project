package com.wayne.domain.usecase.locus

import com.wayne.domain.repository.LocationRepository
import com.wayne.domain.repository.LocusRepository
import javax.inject.Inject

class FinishLocusUseCase @Inject constructor(
    private val locusRepository: LocusRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(locusId: String, endTime: Long) {
        require(locusId.isNotBlank()) { "locusId cannot be blank." }

        val count = locationRepository.countLocationsByLocusId(locusId)

        locusRepository.finishLocus(
            locusId = locusId,
            endTime = endTime,
            count = count
        )
    }
}