package com.wayne.ui_bluetooth.mapper

import com.wayne.bluetooth.model.BluetoothBondState
import com.wayne.bluetooth.model.BluetoothDeviceType
import com.wayne.bluetooth.model.BondedBluetoothDevice
import com.wayne.ui_bluetooth.model.BondedDeviceUiModel
import com.wayne.bluetooth.model.ScannedBluetoothDevice
import com.wayne.ui_bluetooth.model.ScannedDeviceUiModel

fun BondedBluetoothDevice.toUiModel(): BondedDeviceUiModel {
    return BondedDeviceUiModel(
        name = name,
        address = address
    )
}

fun ScannedBluetoothDevice.toUiModel(): ScannedDeviceUiModel {
    return ScannedDeviceUiModel(
        name = name,
        address = address,
        deviceTypeText = "類型: ${deviceType.toText()}",
        bondStateText = "配對狀態: ${bondState.toText()}",
        rssiText = rssi?.let { "RSSI: $it dBm" }
    )
}

private fun BluetoothDeviceType.toText(): String {
    return when (this) {
        BluetoothDeviceType.CLASSIC -> "Classic"
        BluetoothDeviceType.BLE -> "BLE"
        BluetoothDeviceType.DUAL -> "Dual"
        BluetoothDeviceType.UNKNOWN -> "未知"
    }
}

private fun BluetoothBondState.toText(): String {
    return when (this) {
        BluetoothBondState.BONDED -> "已配對"
        BluetoothBondState.BONDING -> "配對中"
        BluetoothBondState.NONE -> "未配對"
        BluetoothBondState.UNKNOWN -> "未知"
    }
}