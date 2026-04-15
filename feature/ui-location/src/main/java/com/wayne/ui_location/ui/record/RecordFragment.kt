package com.wayne.ui_location.ui.record

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.wayne.common.permission.PermissionType
import com.wayne.ui_location.R
import com.wayne.ui_location.databinding.FragmentRecordBinding
import com.wayne.ui_location.navigation.LocationNavArgs
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RecordFragment : BaseFragment<FragmentRecordBinding, RecordViewModel>() {

    companion object {
        private const val TAG = "RecordFragment"
    }

    private val viewModel: RecordViewModel by navGraphViewModels(R.id.page_location_nav_graph) {
        defaultViewModelProviderFactory
    }

    override fun provideViewModel(): RecordViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentRecordBinding {
        return FragmentRecordBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDataBinding()
        setupListeners()
        observeUiState()
    }

    private fun setupDataBinding() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
    }

    private fun setupListeners() {
        binding.editLicensePlate.doAfterTextChanged { editable ->
            if (binding.editLicensePlate.hasFocus()) {
                viewModel.onLicensePlateChanged(editable?.toString().orEmpty())
            }
        }

        binding.btnStart.setOnClickListener {
            val granted = checkPermission(listOf(PermissionType.PERMISSION_LOCATION))
            if (granted) {
                viewModel.onStartClick()
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState
                        .map { it.formattedTime } // 因計時會不斷刷新，為避免其他狀態每次都一起更新，單獨處理
                        .distinctUntilChanged()
                        .collect { time ->
                            binding.tvTimer.text = time
                        }
                }

                launch {
                    viewModel.uiState
                        .map { Triple(it.licensePlate, it.isStarting, it.isRunning) }
                        .distinctUntilChanged()
                        .collect { (licensePlate, isStarting, isRunning) ->
                            renderControls(licensePlate, isStarting, isRunning)
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.isRunning to it.currentLocusId }
                        .distinctUntilChanged()
                        .collect { (isRunning, locusId) ->
                            if (isRunning && !locusId.isNullOrBlank()) {
                                findNavController()
                                    .getBackStackEntry(R.id.page_location_nav_graph)
                                    .savedStateHandle[LocationNavArgs.ARG_LOCUS_ID] = locusId
                            }
                        }
                }
            }
        }
    }

    private fun renderControls(
        licensePlate: String,
        isStarting: Boolean,
        isRunning: Boolean
    ) {
        if (binding.editLicensePlate.text?.toString() != licensePlate) {
            binding.editLicensePlate.setText(licensePlate)
            binding.editLicensePlate.setSelection(licensePlate.length)
        }
        binding.editLicensePlate.isEnabled = !isStarting && !isRunning
        binding.btnStart.isEnabled = licensePlate.isNotBlank() && !isStarting && !isRunning
        binding.btnStop.isEnabled = isRunning
    }
}