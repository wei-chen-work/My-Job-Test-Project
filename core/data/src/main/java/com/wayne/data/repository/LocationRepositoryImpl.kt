package com.wayne.data.repository

import com.wayne.data.datasource.local.LocationLocalDataSource
import com.wayne.domain.model.LocationPoint
import com.wayne.domain.repository.LocationRepository
import com.wayne.location.controller.GpsController
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepositoryImpl @Inject constructor(
    private val gpsController: GpsController,
    private val locationLocalDataSource: LocationLocalDataSource
) : LocationRepository {

    override suspend fun getCurrentLocation(): LocationPoint? {
        return gpsController.getCurrentLocation()
    }

    override fun observeLocationUpdates(intervalMillis: Long): Flow<LocationPoint> {
        return gpsController.observeLocationUpdates(intervalMillis)
    }

    override suspend fun saveLocations(points: List<LocationPoint>) {
        locationLocalDataSource.insertLocations(points)
    }

    override suspend fun getLocationsByLocusId(locusId: String): List<LocationPoint> {
        return locationLocalDataSource.getLocationsByLocusId(locusId)
    }

    override fun observeLocationsByLocusId(locusId: String): Flow<List<LocationPoint>> {
        return locationLocalDataSource.observeLocationsByLocusId(locusId)
    }

    override suspend fun countLocationsByLocusId(locusId: String): Int {
        return locationLocalDataSource.countLocationsByLocusId(locusId)
    }
}