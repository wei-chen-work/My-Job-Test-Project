package com.wayne.battery.provider

import com.wayne.domain.model.BatteryInfo

interface BatteryInfoProvider {
    fun getBatteryInfo(): BatteryInfo
}