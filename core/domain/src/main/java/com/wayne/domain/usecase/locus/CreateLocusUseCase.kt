package com.wayne.domain.usecase.locus

import com.wayne.domain.repository.LocusRepository
import javax.inject.Inject

class CreateLocusUseCase @Inject constructor(
    private val locusRepository: LocusRepository
) {
    suspend operator fun invoke(
        locusId: String,
        licensePlate: String,
        startTime: Long,
    ) {
        require(locusId.isNotBlank()) { "locusId cannot be blank." }
        require(licensePlate.isNotBlank()) { "licensePlate cannot be blank." }

        locusRepository.createLocus(
            locusId = locusId,
            licensePlate = licensePlate,
            startTime = startTime
        )
    }
}