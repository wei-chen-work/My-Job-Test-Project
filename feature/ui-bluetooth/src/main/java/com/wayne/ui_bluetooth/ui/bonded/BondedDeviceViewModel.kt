package com.wayne.ui_bluetooth.ui.bonded

import com.wayne.bluetooth.controller.BluetoothController
import com.wayne.ui_bluetooth.mapper.toUiModel
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class BondedDeviceViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val bluetoothController: BluetoothController
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "BondedDeviceViewModel"
    }

    private val _uiState = MutableStateFlow(BondedUiState())
    val uiState = _uiState.asStateFlow()

    fun loadBondedDevices() {
        if (!bluetoothController.isBluetoothEnabled()) {
            snack.deliver(SnackBar.show(TextContent.Str("請先開啟藍芽")))
            return
        }

        _uiState.update { it.copy(refreshing = true) }

        val devices = bluetoothController.getBondedDevices().map { device ->
            device.toUiModel()
        }

        _uiState.update {
            it.copy(
                refreshing = false,
                bondedDevices = devices
            )
        }
    }
}