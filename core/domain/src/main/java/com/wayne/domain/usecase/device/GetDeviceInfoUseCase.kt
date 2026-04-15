package com.wayne.domain.usecase.device

import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.repository.DeviceRepository
import javax.inject.Inject

class GetDeviceInfoUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository
) {
    operator fun invoke(): DeviceInfo = deviceRepository.getDeviceInfo()
}