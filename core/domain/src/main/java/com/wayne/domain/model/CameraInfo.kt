package com.wayne.domain.model

data class CameraInfo(
    val cameraId: String,
    val lensFacing: String,
    val hardwareLevel: String,
    val sensorOrientation: Int,
    val flashAvailable: Boolean,
    val focalLengths: List<Float>,
    val apertures: List<Float>,
    val jpegResolution: CameraResolution?,
    val videoResolution: CameraResolution?,
    val capabilities: List<String>
)