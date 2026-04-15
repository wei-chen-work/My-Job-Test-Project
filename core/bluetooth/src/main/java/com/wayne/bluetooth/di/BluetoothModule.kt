package com.wayne.bluetooth.di

import com.wayne.bluetooth.ble.BleConnector
import com.wayne.bluetooth.ble.BleConnectorImpl
import com.wayne.bluetooth.ble.BleScanner
import com.wayne.bluetooth.ble.BleScannerImpl
import com.wayne.bluetooth.classic.ClassicConnector
import com.wayne.bluetooth.classic.ClassicConnectorImpl
import com.wayne.bluetooth.classic.ClassicScanner
import com.wayne.bluetooth.classic.ClassicScannerImpl
import com.wayne.bluetooth.controller.AndroidBluetoothController
import com.wayne.bluetooth.controller.BluetoothController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BluetoothModule {
    @Binds
    @Singleton
    abstract fun bindBluetoothController(
        impl: AndroidBluetoothController
    ): BluetoothController

    @Binds
    @Singleton
    abstract fun bindClassicScanner(
        impl: ClassicScannerImpl
    ): ClassicScanner

    @Binds
    @Singleton
    abstract fun bindBleScanner(
        impl: BleScannerImpl
    ): BleScanner

    @Binds
    @Singleton
    abstract fun bindClassicConnector(
        impl: ClassicConnectorImpl
    ): ClassicConnector

    @Binds
    @Singleton
    abstract fun bindBleConnector(
        impl: BleConnectorImpl
    ): BleConnector
}