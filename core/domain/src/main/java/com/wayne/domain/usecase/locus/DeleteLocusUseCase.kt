package com.wayne.domain.usecase.locus

import com.wayne.domain.repository.LocusRepository
import javax.inject.Inject

class DeleteLocusUseCase @Inject constructor(
    private val locusRepository: LocusRepository
) {
    suspend operator fun invoke(locusId: String) {
        require(locusId.isNotBlank()) { "locusId cannot be blank." }
        locusRepository.deleteLocus(locusId)
    }
}