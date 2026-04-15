package com.wayne.bluetooth.model

data class ScannedBluetoothDevice(
    val name: String,
    val address: String,
    val deviceType: BluetoothDeviceType,
    val bondState: BluetoothBondState,
    val rssi: Int?
)