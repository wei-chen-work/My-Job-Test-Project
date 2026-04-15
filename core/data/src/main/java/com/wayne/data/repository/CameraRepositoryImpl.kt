package com.wayne.data.repository

import com.wayne.camera.provider.CameraInfoProvider
import com.wayne.domain.model.CameraInfo
import com.wayne.domain.repository.CameraRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CameraRepositoryImpl @Inject constructor(
    private val cameraInfoProvider: CameraInfoProvider
) : CameraRepository {

    override fun getCameraInfos(): List<CameraInfo> {
        return cameraInfoProvider.getCameraInfos()
    }
}