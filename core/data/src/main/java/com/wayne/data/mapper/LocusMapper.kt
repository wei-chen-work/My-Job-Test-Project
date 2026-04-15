package com.wayne.data.mapper

import com.wayne.database.db.entity.LocusEntity
import com.wayne.domain.model.LocusRecord

fun LocusEntity.toDomain(): LocusRecord {
    return LocusRecord(
        locusId = locusId,
        licensePlate = licensePlate,
        startTime = startTime,
        endTime = endTime,
        count = count
    )
}