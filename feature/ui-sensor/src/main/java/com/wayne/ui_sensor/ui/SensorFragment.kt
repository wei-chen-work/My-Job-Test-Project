package com.wayne.ui_sensor.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wayne.ui_common.base.BaseFragment
import com.wayne.ui_sensor.databinding.FragmentSensorBinding
import com.wayne.ui_sensor.mapper.toSensorValueText
import com.wayne.ui_sensor.mapper.toStaticUiModels
import com.wayne.ui_sensor.model.SensorInfoUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SensorFragment : BaseFragment<FragmentSensorBinding, SensorViewModel>() {

    companion object {
        private const val TAG = "SensorFragment"
    }

    private val viewModel: SensorViewModel by viewModels()

    private var dashboardAdapter: SensorInfoAdapter? = null

    override fun provideViewModel(): SensorViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentSensorBinding {
        return FragmentSensorBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupRecyclerView() {
        dashboardAdapter = SensorInfoAdapter()
        binding.rvDashboard.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDashboard.adapter = dashboardAdapter
        binding.rvDashboard.setHasFixedSize(false)
//        (binding.rvDashboard.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false //關閉刷新動畫
    }

    private fun setupListeners() {
        binding.refreshLayout.setOnRefreshListener {
            viewModel.loadDiagnostics()
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState
                        .map { it.dashboard.isLoading }
                        .distinctUntilChanged()
                        .collect { isLoading ->
                            binding.refreshLayout.isRefreshing = isLoading
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.dashboard }
                        .distinctUntilChanged()
                        .collect { dashboard ->
                            renderStaticList(
                                items = dashboard.toStaticUiModels(),
                                isLoading = dashboard.isLoading
                            )
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.readings }
                        .sample(300)
                        .collect { readings ->
                            readings.forEach { (sensorType, reading) ->
                                dashboardAdapter?.updateSensorReading(
                                    sensorType = sensorType,
                                    valueText = toSensorValueText(sensorType, reading)
                                )
                            }
                        }
                }
            }
        }
    }

    private fun renderStaticList(
        items: List<SensorInfoUiModel>,
        isLoading: Boolean
    ) {
        dashboardAdapter?.submitStaticItems(items)
        binding.tvEmpty.isVisible = items.isEmpty() && !isLoading
        binding.rvDashboard.isVisible = items.isNotEmpty()
    }

    override fun onDestroyView() {
        binding.rvDashboard.adapter = null
        dashboardAdapter = null
        super.onDestroyView()
    }
}