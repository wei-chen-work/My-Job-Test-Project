package com.wayne.ui_bluetooth.ui.connect

import com.wayne.ui_bluetooth.R
import com.wayne.ui_bluetooth.model.ScannedDeviceUiModel

data class ConnectUiState(
    val isBluetoothSupported: Boolean = true,
    val isBluetoothEnabled: Boolean = false,
    val isScanning: Boolean = false,
    val isConnecting: Boolean = false,
    val scannedDevices: List<ScannedDeviceUiModel> = emptyList()
) {
    val supportText: String
        get() = if (isBluetoothSupported) "支援" else "不支援"

    val enableText: String
        get() = if (isBluetoothEnabled) "已開啟" else "未開啟"

    val scannedText: Int
        get() = if (isScanning) R.string.bluetooth_scanning_btn
        else R.string.bluetooth_start_scan_btn

    val scannedMessage: Int
        get() = if (isScanning) R.string.bluetooth_scanning_hint
        else R.string.bluetooth_no_device_found
}