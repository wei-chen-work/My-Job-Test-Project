package com.wayne.battery.di

import com.wayne.battery.provider.AndroidBatteryInfoProvider
import com.wayne.battery.provider.BatteryInfoProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class BatteryModule {
    @Binds
    abstract fun bindBatteryInfoProvider(
        impl: AndroidBatteryInfoProvider
    ): BatteryInfoProvider
}