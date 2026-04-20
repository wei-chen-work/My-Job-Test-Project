package com.wayne.ui_common.base

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.wayne.common.log.Logger
import com.wayne.ui_common.base.viewmodel.BaseActivityViewModel
import com.wayne.ui_common.alert.CustomAlertDialog
import com.wayne.ui_common.dialog.AlertDialogFragment
import com.wayne.ui_common.dialog.ProgressDialogFragment
import com.wayne.ui_common.dialog.showCustomAlertDialog
import com.wayne.ui_common.dialog.showLoadingDialog
import com.wayne.ui_common.snack.SnackBar
import com.wayne.ui_common.snack.showCustomSnackBar
import kotlinx.coroutines.launch

abstract class BaseActivity<VB : ViewBinding, VM : BaseActivityViewModel> : AppCompatActivity() {

    private var _binding: VB? = null
    protected val binding get() = _binding!!
    protected lateinit var baseViewModel: VM

    private var loadingDialog: ProgressDialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseViewModel = provideViewModel()
        _binding = getViewBinding()
        setContentView(binding.root)
        registerAlertDialogResult()
        observe()
    }

    private fun registerAlertDialogResult() {
        supportFragmentManager.setFragmentResultListener(
            AlertDialogFragment.RESULT_KEY,
            this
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

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    baseViewModel.snack.message.collect { message ->
                        Logger.d("observe_snackBar", "$message")
                        handleMessage(message)
                    }
                }

                launch {
                    baseViewModel.loader.loading.collect { loadingState ->
                        Logger.d("observe_loading", "$loadingState")
                        handleLoading(loadingState.isLoading, loadingState.message)
                    }
                }

                launch {
                    baseViewModel.alert.dialog.collect { dialog ->
                        Logger.d("observe_alert_a", "$dialog")
                        handleNotifyDialog(dialog)
                    }
                }
            }
        }
    }

    private fun handleMessage(snackBar: SnackBar) {
        showCustomSnackBar(snackBar.content, binding.root)
    }

    private fun handleLoading(loading: Boolean, message: String?) {
        if (loading) {
            if (loadingDialog == null || !loadingDialog!!.isAdded) {
                // 顯示新的 loading dialog
                loadingDialog = showLoadingDialog(message)
            } else {
                // 更新現有的 dialog
                loadingDialog?.updateMessage(message ?: "請稍後...")
            }
        } else {
            // 關閉 dialog
            loadingDialog?.dismissProgressDialog()
            loadingDialog = null
        }
    }

    private fun handleNotifyDialog(alert: CustomAlertDialog) {
        showCustomAlertDialog(alert)
    }

    protected fun intentLocationService() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        startActivity(intent)
    }

    private fun intentSetting() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${packageName}".toUri()
        }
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

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    // 子類需實現獲取 ViewModel 的方式
    abstract fun provideViewModel(): VM
    // 子類需實現獲取 ViewBinding 的方式
    abstract fun getViewBinding(): VB
}