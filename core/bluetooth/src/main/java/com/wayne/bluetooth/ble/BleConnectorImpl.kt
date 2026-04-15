package com.wayne.bluetooth.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BleConnectorImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BleConnector {

    @Volatile
    private var activeGatt: BluetoothGatt? = null

    @SuppressLint("MissingPermission")
    override suspend fun connect(device: BluetoothDevice) {
        suspendCancellableCoroutine<Unit> { continuation ->
            val callback = object : BluetoothGattCallback() {
                override fun onConnectionStateChange(
                    gatt: BluetoothGatt,
                    status: Int,
                    newState: Int
                ) {
                    when {
                        status == BluetoothGatt.GATT_SUCCESS &&
                                newState == BluetoothProfile.STATE_CONNECTED -> {
                            activeGatt = gatt
                            if (continuation.isActive) continuation.resume(Unit)
                        }

                        newState == BluetoothProfile.STATE_DISCONNECTED -> {
                            runCatching { gatt.close() }
                            if (activeGatt == gatt) {
                                activeGatt = null
                            }
                            if (continuation.isActive) {
                                continuation.resume(Unit)
                            }
                        }
                    }
                }
            }

            val gatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, callback)
            }

            activeGatt = gatt

            continuation.invokeOnCancellation {
                runCatching {
                    gatt.disconnect()
                    gatt.close()
                }
                if (activeGatt == gatt) {
                    activeGatt = null
                }
            }
        }
    }

    override fun disconnect() {
        activeGatt?.let { gatt ->
            runCatching {
                gatt.disconnect()
                gatt.close()
            }
        }
        activeGatt = null
    }
}