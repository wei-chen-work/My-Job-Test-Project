package com.wayne.bluetooth.ble

import com.wayne.bluetooth.model.ScannedBluetoothDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleScannerImpl @Inject constructor() : BleScanner {

    override fun scanDevices(): Flow<ScannedBluetoothDevice> {
        return emptyFlow()
    }

    override fun stopScan() = Unit
}