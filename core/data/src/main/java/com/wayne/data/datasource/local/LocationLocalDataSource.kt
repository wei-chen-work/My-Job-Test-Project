package com.wayne.data.datasource.local

import com.wayne.data.mapper.toData
import com.wayne.data.mapper.toEntity
import com.wayne.database.db.dao.LocationDao
import com.wayne.domain.model.LocationPoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocationLocalDataSource @Inject constructor(
    private val locationDao: LocationDao
) {
    suspend fun insertLocations(points: List<LocationPoint>) {
        locationDao.insertLocationList(points.map { it.toEntity() })
    }

    suspend fun getLocationsByLocusId(locusId: String): List<LocationPoint> {
        return locationDao.getByLocusId(locusId).map { it.toData() }
    }

    fun observeLocationsByLocusId(locusId: String): Flow<List<LocationPoint>> {
        return locationDao.observeByLocusId(locusId)
            .map { list -> list.map { it.toData() } }
    }

    suspend fun countLocationsByLocusId(locusId: String): Int {
        return locationDao.countByLocusId(locusId)
    }
}