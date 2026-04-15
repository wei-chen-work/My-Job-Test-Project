package com.wayne.data.repository

import com.wayne.device.provider.DeviceInfoProvider
import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.model.StorageInfo
import com.wayne.domain.repository.DeviceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepositoryImpl @Inject constructor(
    private val deviceInfoProvider: DeviceInfoProvider
) : DeviceRepository {

    override fun getDeviceInfo(): DeviceInfo {
        return deviceInfoProvider.getDeviceInfo()
    }

    override fun getMemoryInfo(): MemoryInfo {
        return deviceInfoProvider.getMemoryInfo()
    }

    override fun getStorageInfo(): StorageInfo {
        return deviceInfoProvider.getStorageInfo()
    }
}