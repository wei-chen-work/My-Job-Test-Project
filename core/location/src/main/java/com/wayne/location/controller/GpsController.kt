package com.wayne.location.controller

import com.wayne.domain.model.LocationPoint
import kotlinx.coroutines.flow.Flow

interface GpsController {
    suspend fun getCurrentLocation(): LocationPoint?
    fun observeLocationUpdates(intervalMillis: Long = 1000L): Flow<LocationPoint>
}