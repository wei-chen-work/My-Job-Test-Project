package com.wayne.device.di

import com.wayne.device.provider.AndroidDeviceInfoProvider
import com.wayne.device.provider.DeviceInfoProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceModule {
    @Binds
    abstract fun bindDeviceInfoProvider(
        impl: AndroidDeviceInfoProvider
    ): DeviceInfoProvider
}