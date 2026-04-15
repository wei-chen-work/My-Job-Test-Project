package com.wayne.bluetooth.ble

import android.bluetooth.BluetoothDevice

interface BleConnector {
    suspend fun connect(device: BluetoothDevice)
    fun disconnect()
}