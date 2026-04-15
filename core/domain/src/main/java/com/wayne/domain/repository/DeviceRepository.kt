package com.wayne.domain.repository

import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.model.StorageInfo

interface DeviceRepository {
    fun getDeviceInfo(): DeviceInfo

    fun getMemoryInfo(): MemoryInfo

    fun getStorageInfo(): StorageInfo
}
