package com.wayne.location.di

import com.wayne.location.controller.FusedGpsController
import com.wayne.location.controller.GpsController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GpsModule {
    @Binds
    abstract fun bindGpsController(
        impl: FusedGpsController
    ): GpsController
}