package com.wayne.camera.di

import com.wayne.camera.provider.AndroidCameraInfoProvider
import com.wayne.camera.provider.CameraInfoProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {
    @Binds
    abstract fun bindCameraInfoProvider(
        impl: AndroidCameraInfoProvider
    ): CameraInfoProvider
}