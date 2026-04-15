package com.wayne.bluetooth.classic

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import com.wayne.bluetooth.model.BluetoothBondState
import com.wayne.bluetooth.model.BluetoothDeviceType
import com.wayne.bluetooth.model.ScannedBluetoothDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClassicScannerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ClassicScanner {

    private val bluetoothManager: BluetoothManager?
        get() = context.getSystemService(BluetoothManager::class.java)

    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    @SuppressLint("MissingPermission")
    override fun scanDevices(): Flow<ScannedBluetoothDevice> = callbackFlow {
        val adapter = bluetoothAdapter
            ?: run {
                close(IllegalStateException("此裝置不支援藍芽"))
                return@callbackFlow
            }

        if (!adapter.isEnabled) {
            close(IllegalStateException("請先開啟藍芽"))
            return@callbackFlow
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device = intent.readBluetoothDevice() ?: return
                        val rssiRaw = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)
                        val rssi = rssiRaw.takeUnless { it == Short.MIN_VALUE }?.toInt()
                        trySend(device.toScannedBluetoothDevice(rssi))
                    }

                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        close()
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }

        val started = adapter.startDiscovery()
        if (!started) {
            runCatching { context.unregisterReceiver(receiver) }
            close(IllegalStateException("無法開始掃描藍芽裝置"))
            return@callbackFlow
        }

        awaitClose {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopScan() {
        bluetoothAdapter?.takeIf { it.isDiscovering }?.cancelDiscovery()
    }

    @Suppress("DEPRECATION")
    private fun Intent.readBluetoothDevice(): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.toScannedBluetoothDevice(rssi: Int?): ScannedBluetoothDevice {
        return ScannedBluetoothDevice(
            name = name ?: "未命名裝置",
            address = address.orEmpty(),
            deviceType = when (type) {
                BluetoothDevice.DEVICE_TYPE_CLASSIC -> BluetoothDeviceType.CLASSIC
                BluetoothDevice.DEVICE_TYPE_LE -> BluetoothDeviceType.BLE
                BluetoothDevice.DEVICE_TYPE_DUAL -> BluetoothDeviceType.DUAL
                else -> BluetoothDeviceType.UNKNOWN
            },
            bondState = when (bondState) {
                BluetoothDevice.BOND_BONDED -> BluetoothBondState.BONDED
                BluetoothDevice.BOND_BONDING -> BluetoothBondState.BONDING
                BluetoothDevice.BOND_NONE -> BluetoothBondState.NONE
                else -> BluetoothBondState.UNKNOWN
            },
            rssi = rssi
        )
    }
}