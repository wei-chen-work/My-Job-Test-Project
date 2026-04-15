package com.wayne.ui_bluetooth.ui.bonded

import com.wayne.ui_bluetooth.model.BondedDeviceUiModel

data class BondedUiState(
    val refreshing: Boolean = false,
    val bondedDevices: List<BondedDeviceUiModel> = emptyList()
)