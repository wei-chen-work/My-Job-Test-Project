package com.wayne.domain.repository

import com.wayne.domain.model.CameraInfo

interface CameraRepository {
    fun getCameraInfos(): List<CameraInfo>
}