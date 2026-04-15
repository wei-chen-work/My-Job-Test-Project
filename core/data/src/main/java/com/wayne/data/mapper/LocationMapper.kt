package com.wayne.data.mapper

import com.wayne.database.db.entity.LocationEntity
import com.wayne.domain.model.LocationPoint

fun LocationPoint.toEntity(): LocationEntity {
    val requiredLocusId = locusId
        ?: throw IllegalArgumentException("LocationPoint.locusId is required when saving to database")

    return LocationEntity(
        locusId = requiredLocusId,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp
    )
}

fun LocationEntity.toData(): LocationPoint{
    return LocationPoint(
        locusId = locusId,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp
    )
}