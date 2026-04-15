package com.wayne.ui_bluetooth.ui.connect

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wayne.ui_bluetooth.databinding.FragmentConnectBinding
import com.wayne.common.permission.PermissionType
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ConnectFragment : BaseFragment<FragmentConnectBinding, ConnectViewModel>() {

    companion object {
        private const val TAG = "ConnectFragment"
    }

    private val viewModel: ConnectViewModel by viewModels()
    private var scannedDeviceAdapter: ScannedDeviceAdapter? = null

    private val enableBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshBluetoothState()
    }

    override fun provideViewModel(): ConnectViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentConnectBinding {
        return FragmentConnectBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupRecyclerView() {
        scannedDeviceAdapter = ScannedDeviceAdapter(
            onItemClick = { device ->
                if (grantedBluetoothPermission()) {
                    viewModel.connectDevice(device)
                }
            }
        )
        binding.rvScannedDevices.layoutManager = LinearLayoutManager(requireContext())
        binding.rvScannedDevices.adapter = scannedDeviceAdapter
    }

    private fun setupListeners() {
        binding.btnEnableBluetooth.setOnClickListener {
            if (!grantedBluetoothPermission()) return@setOnClickListener

            if (viewModel.uiState.value.isBluetoothEnabled) {
                viewModel.refreshBluetoothState()
                return@setOnClickListener
            }

            enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        }
        binding.btnScannedDevices.setOnClickListener {
            if (!grantedBluetoothPermission()) return@setOnClickListener

            viewModel.startScan()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: ConnectUiState) {
        binding.tvBluetoothSupportValue.text = state.supportText
        binding.tvBluetoothEnabledValue.text = state.enableText

        binding.btnEnableBluetooth.isEnabled = state.isBluetoothSupported
        binding.btnScannedDevices.isEnabled =
            state.isBluetoothSupported &&
                    state.isBluetoothEnabled &&
                    !state.isScanning
        binding.btnScannedDevices.setText(state.scannedText)

        scannedDeviceAdapter?.submitList(state.scannedDevices)

        binding.tvScannedMessage.isVisible = state.scannedDevices.isEmpty()
        binding.tvScannedMessage.setText(state.scannedMessage)
    }

    private fun grantedBluetoothPermission() = checkPermission(listOf(PermissionType.PERMISSION_BLUETOOTH))

    override fun onResume() {
        super.onResume()
        viewModel.refreshBluetoothState()
    }

    override fun onStop() {
        viewModel.stopScan()
        super.onStop()
    }

    override fun onDestroyView() {
        binding.rvScannedDevices.adapter = null
        scannedDeviceAdapter = null
        super.onDestroyView()
    }
}