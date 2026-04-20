package com.wayne.ui_sensor.ui

import com.wayne.domain.model.BatteryInfo
import com.wayne.domain.model.CameraInfo
import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import com.wayne.domain.model.StorageInfo

data class SensorUiState(
    val dashboard: DashboardState = DashboardState(),
    val readings: Map<Int, SensorReading> = emptyMap()
)

data class DashboardState( // 靜態面板資料
    val sensors: List<SensorDescriptor> = emptyList(),
    val cameras: List<CameraInfo> = emptyList(),
    val batteryInfo: BatteryInfo? = null,
    val deviceInfo: DeviceInfo? = null,
    val memoryInfo: MemoryInfo? = null,
    val storageInfo: StorageInfo? = null,
    val isLoading: Boolean = false
)