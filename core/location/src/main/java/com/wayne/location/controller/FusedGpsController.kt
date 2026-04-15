package com.wayne.location.controller

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.wayne.common.permission.PermissionType
import com.wayne.common.permission.PermissionUtils
import com.wayne.domain.model.LocationPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FusedGpsController @Inject constructor(
    @ApplicationContext private val context: Context
) : GpsController {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private fun hasLocationPermission(): Boolean {
        return PermissionUtils.missingPermissions(
            context,
            listOf(PermissionType.PERMISSION_LOCATION)
        ).isEmpty()
    }

    private fun buildLocationRequest(intervalMillis: Long): LocationRequest {
        return LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            intervalMillis
        ).build()
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationPoint? {
        if (!hasLocationPermission()) return null

        return suspendCancellableCoroutine { cont ->
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    fusedClient.removeLocationUpdates(this)

                    val point = result.toLocationPointOrNull()
                    if (cont.isActive) {
                        cont.resumeWith(Result.success(point))
                    }
                }
            }

            fusedClient.requestLocationUpdates(
                buildLocationRequest(intervalMillis = 500L),
                callback,
                Looper.getMainLooper()
            )

            cont.invokeOnCancellation {
                fusedClient.removeLocationUpdates(callback)
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun observeLocationUpdates(intervalMillis: Long): Flow<LocationPoint> = callbackFlow {
        if (!hasLocationPermission()) {
            close(SecurityException("Location permission not granted"))
            return@callbackFlow
        }

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.toLocationPointOrNull()?.let { point ->
                    trySend(point)
                }
            }
        }

        fusedClient.requestLocationUpdates(
            buildLocationRequest(intervalMillis),
            callback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedClient.removeLocationUpdates(callback)
        }
    }

    private fun LocationResult.toLocationPointOrNull(): LocationPoint? {
        return lastLocation?.let {
            LocationPoint(
                latitude = it.latitude,
                longitude = it.longitude,
                timestamp = if (it.time > 0L) it.time else System.currentTimeMillis()
            )
        }
    }
}