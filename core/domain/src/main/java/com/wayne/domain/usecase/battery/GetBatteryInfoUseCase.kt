package com.wayne.domain.usecase.battery

import com.wayne.domain.model.BatteryInfo
import com.wayne.domain.repository.BatteryRepository
import javax.inject.Inject

class GetBatteryInfoUseCase @Inject constructor(
    private val batteryRepository: BatteryRepository
) {
    operator fun invoke(): BatteryInfo = batteryRepository.getBatteryInfo()
}
