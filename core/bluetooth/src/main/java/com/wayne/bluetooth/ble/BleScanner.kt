package com.wayne.bluetooth.ble

import com.wayne.bluetooth.model.ScannedBluetoothDevice
import kotlinx.coroutines.flow.Flow

interface BleScanner {
    fun scanDevices(): Flow<ScannedBluetoothDevice>
    fun stopScan()
}