package com.wayne.domain.model

data class MemoryInfo(
    val totalBytes: Long,
    val availableBytes: Long,
    val isLowMemory: Boolean
)