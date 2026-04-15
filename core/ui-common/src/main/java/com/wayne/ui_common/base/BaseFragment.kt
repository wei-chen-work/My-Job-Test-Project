package com.wayne.ui_common.base

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.wayne.common.log.Logger
import com.wayne.common.permission.PermissionType
import com.wayne.common.permission.PermissionUtils
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.alert.CustomAlertDialog
import com.wayne.ui_common.dialog.AlertDialogFragment
import com.wayne.ui_common.dialog.showCustomAlertDialog
import kotlinx.coroutines.launch

abstract class BaseFragment<VB : ViewBinding, VM : BaseFragmentViewModel> : Fragment() {
    private var _binding: VB? = null
    protected val binding get() = _binding!!

    protected lateinit var baseViewModel: VM

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        handlePermissionResult(permissions)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        baseViewModel = provideViewModel()
        _binding = getViewBinding(inflater, container)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        registerAlertDialogResult()
        observeViewModelAlert()
    }

    private fun registerAlertDialogResult() {
        childFragmentManager.setFragmentResultListener(
            AlertDialogFragment.RESULT_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val action = bundle.getString(AlertDialogFragment.RESULT_ACTION).orEmpty()
            val sourceKey = bundle.getString(AlertDialogFragment.RESULT_SOURCE_KEY).orEmpty()
            val source = resolveAlertSource(sourceKey) ?: return@setFragmentResultListener

            when (action) {
                AlertDialogFragment.ACTION_LEFT -> onDialogLeftClicked(source)
                AlertDialogFragment.ACTION_RIGHT -> onDialogRightClicked(source)
            }
        }
    }

    private fun observeViewModelAlert() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    baseViewModel.alert.dialog.collect { dialog ->
                        Logger.d("observe_alert_f", "$dialog")
                        handleNotifyDialog(dialog)
                    }
                }
            }
        }
    }

    private fun handleNotifyDialog(alert: CustomAlertDialog) {
        showCustomAlertDialog(alert)
    }

    protected fun checkPermission(typeList: List<PermissionType>): Boolean {
        val need = PermissionUtils.missingPermissions(requireContext(), typeList)
        return if (need.isEmpty()) {
            true
        } else {
            permissionLauncher.launch(need)
            false
        }
    }

    private fun handlePermissionResult(permissions: Map<String, Boolean>) {
        val deniedPermissions = permissions.filter { !it.value }.keys
        val deniedForeverPermissions = deniedPermissions.filter { permission ->
            !ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(), permission)
        }

        if (deniedForeverPermissions.isNotEmpty()) {
            val deniedDescriptions = PermissionUtils.joinPermissionDescriptions(deniedForeverPermissions)
            val message = "您已永久拒絕 $deniedDescriptions 權限，請至設定頁面手動開啟"

            baseViewModel.showPermissionFailNotify(message)
        }
    }

    private fun intentSetting() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${requireContext().packageName}".toUri()
        }
        startActivity(intent)
    }

    private fun intentLocationService() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        startActivity(intent)
    }

    protected open fun resolveAlertSource(sourceKey: String): AlertSource? {
        return when (sourceKey) {
            BaseAlertSource.PermissionFail.key -> BaseAlertSource.PermissionFail
            BaseAlertSource.LocationServiceFail.key -> BaseAlertSource.LocationServiceFail
            BaseAlertSource.NoAction.key -> BaseAlertSource.NoAction
            else -> null
        }
    }

    // Dialog 左右按鈕
    protected open fun onDialogLeftClicked(source: AlertSource) {
        when (source) {
            BaseAlertSource.PermissionFail -> { // 權限失敗->設定
                intentSetting()
            }
            BaseAlertSource.LocationServiceFail -> { // 位置失敗->設定
                intentLocationService()
            }
        }
    }
    protected open fun onDialogRightClicked(source: AlertSource) {}

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // 子類需實現獲取 ViewModel 的方式
    abstract fun provideViewModel(): VM
    // 子類需實現獲取 ViewBinding 的方式
    abstract fun getViewBinding(inflater: LayoutInflater, container: ViewGroup?): VB
}