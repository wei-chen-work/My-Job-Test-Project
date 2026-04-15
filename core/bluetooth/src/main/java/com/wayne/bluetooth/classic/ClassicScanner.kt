package com.wayne.bluetooth.classic

import com.wayne.bluetooth.model.ScannedBluetoothDevice
import kotlinx.coroutines.flow.Flow

interface ClassicScanner {
    fun scanDevices(): Flow<ScannedBluetoothDevice>
    fun stopScan()
}