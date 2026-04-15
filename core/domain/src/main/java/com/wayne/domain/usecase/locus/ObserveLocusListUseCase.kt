package com.wayne.domain.usecase.locus

import com.wayne.domain.model.LocusRecord
import com.wayne.domain.repository.LocusRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLocusListUseCase @Inject constructor(
    private val locusRepository: LocusRepository
) {
    operator fun invoke(): Flow<List<LocusRecord>> = locusRepository.observeLocusList()
}