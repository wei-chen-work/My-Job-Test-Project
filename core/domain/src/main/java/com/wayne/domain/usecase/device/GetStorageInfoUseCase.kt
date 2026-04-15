package com.wayne.domain.usecase.device

import com.wayne.domain.model.StorageInfo
import com.wayne.domain.repository.DeviceRepository
import javax.inject.Inject

class GetStorageInfoUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository
) {
    operator fun invoke(): StorageInfo = deviceRepository.getStorageInfo()
}