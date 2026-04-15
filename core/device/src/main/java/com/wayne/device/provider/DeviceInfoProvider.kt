package com.wayne.device.provider

import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.model.StorageInfo

interface DeviceInfoProvider {
    fun getDeviceInfo(): DeviceInfo

    fun getMemoryInfo(): MemoryInfo

    fun getStorageInfo(): StorageInfo
}