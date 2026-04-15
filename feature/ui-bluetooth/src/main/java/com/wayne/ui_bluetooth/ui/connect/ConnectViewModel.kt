package com.wayne.ui_bluetooth.ui.connect

import androidx.lifecycle.viewModelScope
import com.wayne.bluetooth.controller.BluetoothController
import com.wayne.bluetooth.model.BluetoothConnectionState
import com.wayne.bluetooth.model.BluetoothConnectionStatus
import com.wayne.ui_bluetooth.model.ScannedDeviceUiModel
import com.wayne.ui_bluetooth.mapper.toUiModel
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val bluetoothController: BluetoothController
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "ConnectViewModel"
    }

    private val _uiState = MutableStateFlow(ConnectUiState())
    val uiState = _uiState.asStateFlow()

    private var scanJob: Job? = null
    private var connectJob: Job? = null

    init {
        refreshBluetoothState()
        observeConnectionState()
    }

    fun refreshBluetoothState() {
        val isSupported = bluetoothController.isBluetoothSupported()
        val isEnabled = bluetoothController.isBluetoothEnabled()

        if (!isEnabled) {
            stopScan()
        }

        _uiState.update {
            it.copy(
                isBluetoothSupported = isSupported,
                isBluetoothEnabled = isEnabled,
                isScanning = if (isEnabled) bluetoothController.isDiscovering() else false
            )
        }
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            bluetoothController.connectionState.collect { state ->
                renderConnectionState(state)
            }
        }
    }

    /***********************************************Scan***************************************************/

    fun startScan() {
        val currentState = _uiState.value

        if (!currentState.isBluetoothSupported) {
            snack.deliver(SnackBar.show(TextContent.Str("此裝置不支援藍芽")))
            return
        }

        if (!currentState.isBluetoothEnabled) {
            snack.deliver(SnackBar.show(TextContent.Str("請先開啟藍芽")))
            return
        }

        stopScan(clearDevices = false)

        _uiState.update {
            it.copy(
                isScanning = true,
                scannedDevices = emptyList()
            )
        }

        scanJob = viewModelScope.launch {
            bluetoothController.scanDevices()
                .catch { throwable ->
                    snack.deliver(SnackBar.show(TextContent.Str(throwable.message ?: "掃描藍芽裝置失敗")))
                }
                .collect { device ->
                    appendScannedDevice(device.toUiModel())
                }

            _uiState.update {
                it.copy(isScanning = false)
            }
        }
    }

    fun stopScan(clearDevices: Boolean = false) {
        scanJob?.cancel()
        scanJob = null
        bluetoothController.stopScan()

        _uiState.update {
            it.copy(
                isScanning = false,
                scannedDevices = if (clearDevices) emptyList() else it.scannedDevices
            )
        }
    }

    /*******************************************Connect******************************************************/

    fun connectDevice(device: ScannedDeviceUiModel) {
        if (_uiState.value.isConnecting) {
            snack.deliver(SnackBar.show(TextContent.Str("目前已有連線流程進行中")))
            return
        }

        stopScan(clearDevices = false)

        connectJob?.cancel()
        connectJob = viewModelScope.launch {
            runCatching {
                bluetoothController.connectDevice(device.address)
            }.onFailure { throwable ->
                snack.deliver(SnackBar.show(TextContent.Str(throwable.message ?: "連線失敗")))
            }
        }
    }

    fun disconnectDevice() {
        connectJob?.cancel()
        connectJob = null
        bluetoothController.disconnectDevice()
    }

    /******************************************************************************************************/

    private fun appendScannedDevice(device: ScannedDeviceUiModel) {
        _uiState.update { state ->
            val updatedList = state.scannedDevices
                .filterNot { it.address == device.address }
                .plus(device)
                .sortedWith(compareBy<ScannedDeviceUiModel> { it.name.lowercase() }.thenBy { it.address })

            state.copy(scannedDevices = updatedList)
        }
    }

    private fun renderConnectionState(state: BluetoothConnectionState) {
        _uiState.update {
            it.copy(
                isConnecting = state.status == BluetoothConnectionStatus.PAIRING ||
                        state.status == BluetoothConnectionStatus.CONNECTING,
            )
        }
    }

    override fun onCleared() {
        disconnectDevice()
        stopScan()
        super.onCleared()
    }
}