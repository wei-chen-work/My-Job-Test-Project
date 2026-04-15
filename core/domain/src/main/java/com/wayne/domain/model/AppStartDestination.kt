package com.wayne.domain.model

sealed interface AppStartDestination {
    data object FirstLaunch : AppStartDestination
    data object NeedLogin : AppStartDestination
    data object Authenticated : AppStartDestination
}