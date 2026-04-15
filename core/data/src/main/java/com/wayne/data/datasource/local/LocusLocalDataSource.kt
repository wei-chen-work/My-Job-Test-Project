package com.wayne.data.datasource.local

import com.wayne.database.db.dao.LocusDao
import com.wayne.database.db.dao.LocusTransactionDao
import com.wayne.database.db.entity.LocusEntity
import javax.inject.Inject

class LocusLocalDataSource @Inject constructor(
    private val locusDao: LocusDao,
    private val locusTransactionDao: LocusTransactionDao
) {
    suspend fun insertLocus(
        locusId: String,
        licensePlate: String,
        startTime: Long,
        endTime: Long?,
        count: Int
    ) {
        locusDao.insertLocus(
            LocusEntity(
                locusId = locusId,
                licensePlate = licensePlate,
                startTime = startTime,
                endTime = endTime,
                count = count
            )
        )
    }

    fun observeAllLocus() = locusDao.observeAllLocus()

    suspend fun finishLocus(
        locusId: String,
        endTime: Long,
        count: Int
    ) {
        locusDao.updateFinish(
            locusId = locusId,
            endTime = endTime,
            count = count
        )
    }

    suspend fun deleteLocusCascade(locusId: String) {
        locusTransactionDao.deleteLocusCascade(locusId)
    }
}