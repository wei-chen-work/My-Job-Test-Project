package com.wayne.domain.model

data class CameraResolution(
    val width: Int,
    val height: Int
) {
    val megapixels: Float
        get() = (width * height) / 1_000_000f
}