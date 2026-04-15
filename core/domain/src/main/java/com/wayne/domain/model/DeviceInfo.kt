package com.wayne.domain.model

data class DeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val hardware: String,
    val product: String,
    val board: String,
    val androidVersion: String,
    val sdkInt: Int,
    val securityPatch: String?,
    val supportedAbis: List<String>
)