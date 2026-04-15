package com.wayne.bluetooth.classic

import android.bluetooth.BluetoothDevice

interface ClassicConnector {
    suspend fun connect(device: BluetoothDevice)
    fun disconnect()
}