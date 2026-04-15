package com.wayne.domain.usecase.camera

import com.wayne.domain.model.CameraInfo
import com.wayne.domain.repository.CameraRepository
import javax.inject.Inject

class GetCameraInfosUseCase @Inject constructor(
    private val cameraRepository: CameraRepository
) {
    operator fun invoke(): List<CameraInfo> = cameraRepository.getCameraInfos()
}