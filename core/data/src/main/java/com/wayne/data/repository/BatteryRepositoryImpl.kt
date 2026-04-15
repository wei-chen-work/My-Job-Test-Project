package com.wayne.data.repository

import com.wayne.battery.provider.BatteryInfoProvider
import com.wayne.domain.model.BatteryInfo
import com.wayne.domain.repository.BatteryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryRepositoryImpl @Inject constructor(
    private val batteryInfoProvider: BatteryInfoProvider
) : BatteryRepository {

    override fun getBatteryInfo(): BatteryInfo {
        return batteryInfoProvider.getBatteryInfo()
    }
}