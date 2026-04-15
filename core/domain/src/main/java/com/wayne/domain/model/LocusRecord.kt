package com.wayne.domain.model

data class LocusRecord(
    val locusId: String,
    val licensePlate: String,
    val startTime: Long,
    val endTime: Long?,
    val count: Int
)