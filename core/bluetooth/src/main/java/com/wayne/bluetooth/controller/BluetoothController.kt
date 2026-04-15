package com.wayne.bluetooth.controller

import com.wayne.bluetooth.model.BluetoothConnectionState
import com.wayne.bluetooth.model.BondedBluetoothDevice
import com.wayne.bluetooth.model.ScannedBluetoothDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BluetoothController {
    val connectionState: StateFlow<BluetoothConnectionState>

    fun isBluetoothSupported(): Boolean
    fun isBluetoothEnabled(): Boolean
    fun isDiscovering(): Boolean

    fun getBondedDevices(): List<BondedBluetoothDevice>
    fun scanDevices(): Flow<ScannedBluetoothDevice>
    fun stopScan()

    suspend fun connectDevice(address: String)
    fun disconnectDevice()
}