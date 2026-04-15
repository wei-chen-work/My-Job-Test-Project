package com.wayne.camera.provider

import com.wayne.domain.model.CameraInfo

interface CameraInfoProvider {
    fun getCameraInfos(): List<CameraInfo>
}