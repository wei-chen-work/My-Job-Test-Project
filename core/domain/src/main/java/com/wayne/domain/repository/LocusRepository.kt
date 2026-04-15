package com.wayne.domain.repository

import com.wayne.domain.model.LocusRecord
import kotlinx.coroutines.flow.Flow

interface LocusRepository {
    suspend fun createLocus(
        locusId: String,
        licensePlate: String,
        startTime: Long,
        endTime: Long? = null,
        count: Int = 0
    )

    fun observeLocusList(): Flow<List<LocusRecord>>

    suspend fun finishLocus(
        locusId: String,
        endTime: Long,
        count: Int
    )

    suspend fun deleteLocus(locusId: String)
}