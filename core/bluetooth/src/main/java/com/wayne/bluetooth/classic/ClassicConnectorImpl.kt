package com.wayne.bluetooth.classic

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class ClassicConnectorImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ClassicConnector {

    companion object {
        private val SPP_UUID: UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB") // 藍芽接口默認值
        private const val UUID_FETCH_TIMEOUT_MS = 5_000L
    }

    @Volatile
    private var activeSocket: BluetoothSocket? = null

    @SuppressLint("MissingPermission")
    override suspend fun connect(device: BluetoothDevice) {
        if (device.bondState != BluetoothDevice.BOND_BONDED) {
            val bonded = awaitBond(device)
            if (!bonded) {
                throw IllegalStateException("配對失敗或已取消")
            }
        }

        val candidateUuids = buildCandidateUuids(device)
        var lastError: IOException? = null

        withContext(Dispatchers.IO) {
            for (uuid in candidateUuids) {
                val socket = try {
                    device.createRfcommSocketToServiceRecord(uuid)
                } catch (e: IOException) {
                    lastError = e
                    null
                }

                if (socket == null) continue

                try {
                    socket.connect()
                    activeSocket = socket
                    lastError = null
                    return@withContext
                } catch (e: IOException) {
                    lastError = e
                    runCatching { socket.close() }
                }
            }
        }

        if (activeSocket == null) {
            throw IllegalStateException(
                lastError?.message ?: "Classic 連線失敗，找不到可用的 RFCOMM 通道"
            )
        }
    }

    override fun disconnect() {
        activeSocket?.let { runCatching { it.close() } }
        activeSocket = null
    }

    @SuppressLint("MissingPermission")
    private suspend fun awaitBond(device: BluetoothDevice): Boolean {
        if (device.bondState == BluetoothDevice.BOND_BONDED) return true

        return suspendCancellableCoroutine { continuation ->
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent?.action != BluetoothDevice.ACTION_BOND_STATE_CHANGED) return
                    val bondDevice = intent.readBluetoothDevice() ?: return
                    if (bondDevice.address != device.address) return

                    val state = intent.getIntExtra(
                        BluetoothDevice.EXTRA_BOND_STATE,
                        BluetoothDevice.ERROR
                    )

                    when (state) {
                        BluetoothDevice.BOND_BONDED -> {
                            runCatching { this@ClassicConnectorImpl.context.unregisterReceiver(this) }
                            if (continuation.isActive) continuation.resume(true)
                        }

                        BluetoothDevice.BOND_NONE -> {
                            runCatching { this@ClassicConnectorImpl.context.unregisterReceiver(this) }
                            if (continuation.isActive) continuation.resume(false)
                        }
                    }
                }
            }

            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED),
                ContextCompat.RECEIVER_EXPORTED
            )

            val started = device.createBond()
            if (!started) {
                runCatching { context.unregisterReceiver(receiver) }
                if (continuation.isActive) continuation.resume(false)
                return@suspendCancellableCoroutine
            }

            continuation.invokeOnCancellation {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun buildCandidateUuids(device: BluetoothDevice): List<UUID> {
        val result = linkedSetOf<UUID>()

        device.uuids?.mapNotNull { it?.uuid }?.let(result::addAll)

        if (result.isEmpty()) {
            val fetched = withTimeoutOrNull(UUID_FETCH_TIMEOUT_MS) {
                awaitDeviceUuids(device)
            }.orEmpty()
            result.addAll(fetched)
        }

        result.add(SPP_UUID)
        return result.toList()
    }

    @SuppressLint("MissingPermission")
    private suspend fun awaitDeviceUuids(device: BluetoothDevice): List<UUID> {
        return suspendCancellableCoroutine { continuation ->
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent?.action != BluetoothDevice.ACTION_UUID) return
                    val uuidDevice = intent.readBluetoothDevice() ?: return
                    if (uuidDevice.address != device.address) return

                    val uuids = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableArrayExtra(
                            BluetoothDevice.EXTRA_UUID,
                            android.os.ParcelUuid::class.java
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableArrayExtra(BluetoothDevice.EXTRA_UUID)
                    }
                        .orEmpty()
                        .mapNotNull { (it as? android.os.ParcelUuid)?.uuid }

                    runCatching { this@ClassicConnectorImpl.context.unregisterReceiver(this) }
                    if (continuation.isActive) continuation.resume(uuids)
                }
            }

            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(BluetoothDevice.ACTION_UUID),
                ContextCompat.RECEIVER_EXPORTED
            )

            val started = device.fetchUuidsWithSdp()
            if (!started) {
                runCatching { context.unregisterReceiver(receiver) }
                if (continuation.isActive) continuation.resume(emptyList())
                return@suspendCancellableCoroutine
            }

            continuation.invokeOnCancellation {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun Intent.readBluetoothDevice(): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }
}