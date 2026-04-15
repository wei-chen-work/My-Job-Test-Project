package com.wayne.domain.repository

import com.wayne.domain.model.BatteryInfo

interface BatteryRepository {
    fun getBatteryInfo(): BatteryInfo
}