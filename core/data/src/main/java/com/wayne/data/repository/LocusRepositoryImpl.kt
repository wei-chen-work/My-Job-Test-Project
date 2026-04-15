package com.wayne.data.repository

import com.wayne.data.datasource.local.LocusLocalDataSource
import com.wayne.data.mapper.toDomain
import com.wayne.domain.model.LocusRecord
import com.wayne.domain.repository.LocusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocusRepositoryImpl @Inject constructor(
    private val locusLocalDataSource: LocusLocalDataSource
) : LocusRepository {

    override suspend fun createLocus(
        locusId: String,
        licensePlate: String,
        startTime: Long,
        endTime: Long?,
        count: Int
    ) {
        locusLocalDataSource.insertLocus(
            locusId = locusId,
            licensePlate = licensePlate,
            startTime = startTime,
            endTime = endTime,
            count = count
        )
    }

    override fun observeLocusList(): Flow<List<LocusRecord>> {
        return locusLocalDataSource.observeAllLocus()
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun finishLocus(
        locusId: String,
        endTime: Long,
        count: Int
    ) {
        locusLocalDataSource.finishLocus(
            locusId = locusId,
            endTime = endTime,
            count = count
        )
    }

    override suspend fun deleteLocus(locusId: String) {
        locusLocalDataSource.deleteLocusCascade(locusId)
    }
}