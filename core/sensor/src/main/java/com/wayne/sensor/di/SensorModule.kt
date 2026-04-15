package com.wayne.sensor.di

import com.wayne.sensor.controller.AndroidSensorController
import com.wayne.sensor.controller.SensorController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SensorModule {
    @Binds
    abstract fun bindSensorController(
        impl: AndroidSensorController
    ): SensorController
}