package com.wayne.data.di

import com.wayne.data.repository.AppLaunchRepositoryImpl
import com.wayne.data.repository.AuthRepositoryImpl
import com.wayne.data.repository.BatteryRepositoryImpl
import com.wayne.data.repository.CameraRepositoryImpl
import com.wayne.data.repository.DeviceRepositoryImpl
import com.wayne.data.repository.LocationRepositoryImpl
import com.wayne.data.repository.LocusRepositoryImpl
import com.wayne.data.repository.SensorRepositoryImpl
import com.wayne.data.repository.SessionRepositoryImpl
import com.wayne.domain.repository.AppLaunchRepository
import com.wayne.domain.repository.AuthRepository
import com.wayne.domain.repository.BatteryRepository
import com.wayne.domain.repository.CameraRepository
import com.wayne.domain.repository.DeviceRepository
import com.wayne.domain.repository.LocationRepository
import com.wayne.domain.repository.LocusRepository
import com.wayne.domain.repository.SensorRepository
import com.wayne.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindAppLaunchRepository(
        impl: AppLaunchRepositoryImpl
    ): AppLaunchRepository

    @Binds
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    abstract fun bindLocusRepository(
        impl: LocusRepositoryImpl
    ): LocusRepository

    @Binds
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository

    @Binds
    abstract fun bindSensorRepository(
        impl: SensorRepositoryImpl
    ): SensorRepository

    @Binds
    abstract fun bindCameraRepository(
        impl: CameraRepositoryImpl
    ): CameraRepository

    @Binds
    abstract fun bindBatteryRepository(
        impl: BatteryRepositoryImpl
    ): BatteryRepository

    @Binds
    abstract fun bindDeviceRepository(
        impl: DeviceRepositoryImpl
    ): DeviceRepository
}