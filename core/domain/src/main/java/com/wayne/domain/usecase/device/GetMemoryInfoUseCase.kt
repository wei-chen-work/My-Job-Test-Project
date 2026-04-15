package com.wayne.domain.usecase.device

import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.repository.DeviceRepository
import javax.inject.Inject

class GetMemoryInfoUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository
) {
    operator fun invoke(): MemoryInfo = deviceRepository.getMemoryInfo()
}
