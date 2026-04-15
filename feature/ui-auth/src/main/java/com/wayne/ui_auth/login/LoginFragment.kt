package com.wayne.ui_auth.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.wayne.ui_auth.R
import com.wayne.ui_auth.databinding.FragmentLoginBinding
import com.wayne.common.log.Logger
import com.wayne.common.navigation.NavRoutes
import com.wayne.common.permission.PermissionType
import com.wayne.ui_common.base.BaseFragment
import com.wayne.ui_common.model.TextContent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding, LoginViewModel>() {

    companion object {
        private const val TAG = "LoginFragment"
        private const val ARG_NEED_INITIAL_PERMISSION = "need_initial_permission"
    }

    private val viewModel: LoginViewModel by viewModels()
    private var hasRequestedInitialPermission = false

    override fun provideViewModel(): LoginViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentLoginBinding {
        return FragmentLoginBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDataBinding()
        setupListeners()
        observeUiState()
        observeNavigationEvent()
        requestInitialPermissionIfNeeded()
    }

    private fun setupDataBinding() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
    }

    private fun setupListeners() {
        binding.loginIdEdit.doAfterTextChanged { editable ->
            val newValue = editable?.toString().orEmpty()
            if (binding.loginIdEdit.hasFocus()) {
                viewModel.onUserIdChanged(newValue)
            }
        }

        binding.loginPasswordEdit.doAfterTextChanged { editable ->
            val newValue = editable?.toString().orEmpty()
            if (binding.loginPasswordEdit.hasFocus()) {
                viewModel.onPasswordChanged(newValue)
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun observeNavigationEvent() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.navigationEvent.collect { event ->
                    when (event) {
                        LoginNavigationEvent.NavigateToHome -> navigateToHome()
                    }
                }
            }
        }
    }

    private fun requestInitialPermissionIfNeeded() {
        val needInitialPermission =
            arguments?.getBoolean(ARG_NEED_INITIAL_PERMISSION, false) == true

        if (needInitialPermission && !hasRequestedInitialPermission) {
            hasRequestedInitialPermission = true
            checkAllPermission()
        }
    }

    private fun render(state: LoginUiState) {
        Logger.d(TAG,"state:$state")
        if (binding.loginIdEdit.text?.toString() != state.userId) {
            binding.loginIdEdit.setText(state.userId)
            binding.loginIdEdit.setSelection(state.userId.length)
        }

        if (binding.loginPasswordEdit.text?.toString() != state.password) {
            binding.loginPasswordEdit.setText(state.password)
            binding.loginPasswordEdit.setSelection(state.password.length)
        }

        if (binding.loginPasswordEdit.inputType != state.passwordInputType) {
            binding.loginPasswordEdit.inputType = state.passwordInputType
            binding.loginPasswordEdit.setSelection(binding.loginPasswordEdit.text?.length ?: 0)
        }

        binding.imgEye.setImageResource(state.eyeIconRes)
        binding.loginBtn.isEnabled = state.isLoginBtnEnabled

        binding.loginErrorMessage.text = when (val msg = state.message) {
            is TextContent.Res -> getString(msg.resId)
            is TextContent.Str -> msg.text
            null -> ""
        }
    }

    private fun navigateToHome() {
        findNavController().navigate(
            NavRoutes.LOCATION_HOME.toUri(),
            navOptions {
                popUpTo(R.id.auth_nav_graph) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        )
    }

    private fun checkAllPermission() {
        checkPermission(PermissionType.entries)
    }
}