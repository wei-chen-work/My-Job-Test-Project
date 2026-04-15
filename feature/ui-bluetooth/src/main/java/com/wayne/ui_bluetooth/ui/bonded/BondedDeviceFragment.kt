package com.wayne.ui_bluetooth.ui.bonded

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wayne.common.permission.PermissionType
import com.wayne.ui_bluetooth.databinding.FragmentBondedDeviceBinding
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BondedDeviceFragment : BaseFragment<FragmentBondedDeviceBinding, BondedDeviceViewModel>() {

    companion object {
        private const val TAG = "BondedDeviceFragment"
    }

    private val viewModel: BondedDeviceViewModel by viewModels()
    private var bondedDeviceAdapter: BondedDeviceAdapter? = null

    override fun provideViewModel(): BondedDeviceViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentBondedDeviceBinding {
        return FragmentBondedDeviceBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setListener()
        observeUiState()
        getBondedList()
    }

    private fun setupRecyclerView() {
        bondedDeviceAdapter = BondedDeviceAdapter()
        binding.rvBonded.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBonded.adapter = bondedDeviceAdapter
    }

    private fun setListener(){
        binding.refreshLayout.setOnRefreshListener {
            getBondedList()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun getBondedList() {
        val granted = checkPermission(listOf(PermissionType.PERMISSION_BLUETOOTH))
        if (granted) {
            viewModel.loadBondedDevices()
        }
    }

    private fun render(state: BondedUiState) {
        binding.refreshLayout.isRefreshing = state.refreshing
        bondedDeviceAdapter?.submitList(state.bondedDevices)
        binding.tvEmpty.visibility =
            if (state.bondedDevices.isEmpty()) View.VISIBLE else View.GONE
    }
}