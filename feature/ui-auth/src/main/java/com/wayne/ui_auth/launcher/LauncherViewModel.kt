package com.wayne.ui_auth.launcher

import androidx.lifecycle.viewModelScope
import com.wayne.domain.model.AppStartDestination
import com.wayne.domain.repository.AppLaunchRepository
import com.wayne.domain.usecase.CheckAppStartRouteUseCase
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LauncherViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val checkAppStartRouteUseCase: CheckAppStartRouteUseCase,
    private val appLaunchRepository: AppLaunchRepository,
) : BaseFragmentViewModel(loader, snack, alert) {

    private val _route = MutableStateFlow<LauncherRoute?>(null)
    val route: StateFlow<LauncherRoute?> = _route.asStateFlow()

    fun decideStartDestination() {
        viewModelScope.launch {
            val destination = checkAppStartRouteUseCase()
            _route.value = mapToRoute(destination)
        }
    }

    fun markFirstLaunchHandled() {
        viewModelScope.launch {
            appLaunchRepository.markFirstLaunchHandled()
        }
    }

    private fun mapToRoute(destination: AppStartDestination): LauncherRoute {
        return when (destination) {
            AppStartDestination.FirstLaunch -> LauncherRoute.PermissionGuide
            AppStartDestination.NeedLogin -> LauncherRoute.Login
            AppStartDestination.Authenticated -> LauncherRoute.Home
        }
    }
}