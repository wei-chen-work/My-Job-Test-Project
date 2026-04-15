package com.wayne.domain.repository

import com.wayne.domain.model.LocationPoint
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    suspend fun getCurrentLocation(): LocationPoint?

    fun observeLocationUpdates(intervalMillis: Long = 1000L): Flow<LocationPoint>

    suspend fun saveLocations(points: List<LocationPoint>)

    suspend fun getLocationsByLocusId(locusId: String): List<LocationPoint>

    fun observeLocationsByLocusId(locusId: String): Flow<List<LocationPoint>>

    suspend fun countLocationsByLocusId(locusId: String): Int
}