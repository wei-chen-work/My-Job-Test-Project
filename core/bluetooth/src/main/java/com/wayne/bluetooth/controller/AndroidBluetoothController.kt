package com.wayne.bluetooth.controller

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import com.wayne.bluetooth.ble.BleConnector
import com.wayne.bluetooth.ble.BleScanner
import com.wayne.bluetooth.classic.ClassicConnector
import com.wayne.bluetooth.classic.ClassicScanner
import com.wayne.bluetooth.model.BluetoothConnectionState
import com.wayne.bluetooth.model.BluetoothConnectionStatus
import com.wayne.bluetooth.model.BluetoothConnectionTransport
import com.wayne.bluetooth.model.BluetoothDeviceType
import com.wayne.bluetooth.model.BondedBluetoothDevice
import com.wayne.bluetooth.model.ScannedBluetoothDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidBluetoothController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val classicScanner: ClassicScanner,
    private val bleScanner: BleScanner,
    private val classicConnector: ClassicConnector,
    private val bleConnector: BleConnector
) : BluetoothController {

    private val bluetoothManager: BluetoothManager?
        get() = context.getSystemService(BluetoothManager::class.java)

    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private val connectMutex = Mutex()

    private val _connectionState = MutableStateFlow(BluetoothConnectionState())
    override val connectionState: StateFlow<BluetoothConnectionState> = _connectionState.asStateFlow()

    override fun isBluetoothSupported(): Boolean =
        bluetoothAdapter != null

    override fun isBluetoothEnabled(): Boolean =
        bluetoothAdapter?.isEnabled == true

    override fun isDiscovering(): Boolean =
        bluetoothAdapter?.isDiscovering == true

    @SuppressLint("MissingPermission")
    override fun getBondedDevices(): List<BondedBluetoothDevice> {
        val devices = bluetoothAdapter?.bondedDevices.orEmpty()
        return devices.map { device ->
            BondedBluetoothDevice(
                name = device.name ?: "未命名裝置",
                address = device.address ?: ""
            )
        }.sortedBy { it.name.lowercase() }
    }

    override fun scanDevices(): Flow<ScannedBluetoothDevice> {
        return merge(
            classicScanner.scanDevices(),
            bleScanner.scanDevices()
        )
    }

    override fun stopScan() {
        classicScanner.stopScan()
        bleScanner.stopScan()
    }

    @SuppressLint("MissingPermission")
    override suspend fun connectDevice(address: String) {
        connectMutex.withLock {
            val adapter = bluetoothAdapter
                ?: throw IllegalStateException("此裝置不支援藍芽")

            if (!adapter.isEnabled) {
                throw IllegalStateException("請先開啟藍芽")
            }

            val device = try {
                adapter.getRemoteDevice(address)
            } catch (_: IllegalArgumentException) {
                throw IllegalStateException("找不到指定的藍芽裝置")
            }

            disconnectDevice()
            stopScan()

            when (toDeviceType(device.type)) {
                BluetoothDeviceType.BLE -> {
                    _connectionState.value = BluetoothConnectionState(
                        status = BluetoothConnectionStatus.CONNECTING,
                        deviceName = device.name ?: "未命名裝置",
                        deviceAddress = device.address.orEmpty(),
                        transport = BluetoothConnectionTransport.BLE,
                        message = "BLE 連線中..."
                    )
                    bleConnector.connect(device)
                    _connectionState.value = _connectionState.value.copy(
                        status = BluetoothConnectionStatus.CONNECTED,
                        message = "BLE 已連線"
                    )
                }

                BluetoothDeviceType.CLASSIC,
                BluetoothDeviceType.DUAL,
                BluetoothDeviceType.UNKNOWN -> {
                    _connectionState.value = BluetoothConnectionState(
                        status = BluetoothConnectionStatus.CONNECTING,
                        deviceName = device.name ?: "未命名裝置",
                        deviceAddress = device.address.orEmpty(),
                        transport = BluetoothConnectionTransport.CLASSIC,
                        message = "Classic 連線中..."
                    )
                    classicConnector.connect(device)
                    _connectionState.value = _connectionState.value.copy(
                        status = BluetoothConnectionStatus.CONNECTED,
                        message = "Classic 已連線"
                    )
                }
            }
        }
    }

    override fun disconnectDevice() {
        runCatching { classicConnector.disconnect() }
        runCatching { bleConnector.disconnect() }

        val current = _connectionState.value
        _connectionState.value = BluetoothConnectionState(
            status = BluetoothConnectionStatus.DISCONNECTED,
            deviceName = current.deviceName,
            deviceAddress = current.deviceAddress,
            transport = current.transport,
            message = if (current.deviceAddress.isNullOrEmpty()) {
                "目前沒有連線中的裝置"
            } else {
                "已中斷連線"
            }
        )
    }

    private fun toDeviceType(type: Int): BluetoothDeviceType {
        return when (type) {
            BluetoothDevice.DEVICE_TYPE_CLASSIC -> BluetoothDeviceType.CLASSIC
            BluetoothDevice.DEVICE_TYPE_LE -> BluetoothDeviceType.BLE
            BluetoothDevice.DEVICE_TYPE_DUAL -> BluetoothDeviceType.DUAL
            BluetoothDevice.DEVICE_TYPE_UNKNOWN -> BluetoothDeviceType.UNKNOWN
            else -> BluetoothDeviceType.UNKNOWN
        }
    }
}