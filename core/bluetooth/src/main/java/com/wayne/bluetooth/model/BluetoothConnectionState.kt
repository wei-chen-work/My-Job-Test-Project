package com.wayne.bluetooth.model

data class BluetoothConnectionState(
    val status: BluetoothConnectionStatus = BluetoothConnectionStatus.IDLE,
    val deviceName: String? = null,
    val deviceAddress: String? = null,
    val transport: BluetoothConnectionTransport? = null,
    val message: String? = null
)