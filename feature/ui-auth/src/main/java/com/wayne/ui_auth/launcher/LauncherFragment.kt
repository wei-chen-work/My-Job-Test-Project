package com.wayne.ui_auth.launcher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.wayne.ui_auth.R
import com.wayne.common.navigation.NavRoutes
import com.wayne.ui_auth.databinding.FragmentLauncherBinding
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**用來作引導的空白頁*/
@AndroidEntryPoint
class LauncherFragment : BaseFragment<FragmentLauncherBinding, LauncherViewModel>() {

    companion object {
        const val ARG_NEED_INITIAL_PERMISSION = "need_initial_permission"
    }

    private val viewModel: LauncherViewModel by viewModels()

    override fun provideViewModel(): LauncherViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentLauncherBinding {
        return FragmentLauncherBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeRoute()
        viewModel.decideStartDestination()
    }

    private fun observeRoute() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.route.collect { route ->
                    when (route) {
                        LauncherRoute.PermissionGuide -> {
                            viewModel.markFirstLaunchHandled()
                            findNavController().navigate(
                                R.id.action_launcherFragment_to_loginFragment,
                                Bundle().apply {
                                    putBoolean(ARG_NEED_INITIAL_PERMISSION, true)
                                }
                            )
                        }

                        LauncherRoute.Login -> {
                            findNavController().navigate(
                                R.id.action_launcherFragment_to_loginFragment
                            )
                        }

                        LauncherRoute.Home -> {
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

                        null -> Unit
                    }
                }
            }
        }
    }
}