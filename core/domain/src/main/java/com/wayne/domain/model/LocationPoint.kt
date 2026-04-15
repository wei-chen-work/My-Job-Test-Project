package com.wayne.domain.model

// 座標資料
data class LocationPoint(
    val locusId: String? = null,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long
)