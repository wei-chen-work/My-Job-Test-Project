package com.wayne.domain.usecase

import com.wayne.domain.model.AppStartDestination
import com.wayne.domain.repository.AppLaunchRepository
import com.wayne.domain.repository.SessionRepository
import javax.inject.Inject

class CheckAppStartRouteUseCase @Inject constructor(
    private val appLaunchRepository: AppLaunchRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(): AppStartDestination {
        return if (appLaunchRepository.isFirstLaunch()) {
            AppStartDestination.FirstLaunch
        } else {
            val token = sessionRepository.getAccessToken()
            if (token.isBlank()) {
                AppStartDestination.NeedLogin
            } else {
                AppStartDestination.Authenticated
            }
        }
    }
}