package com.wayne.domain.model

data class StorageInfo(
    val totalBytes: Long,
    val freeBytes: Long,
    val label: String = "Internal Storage"
)