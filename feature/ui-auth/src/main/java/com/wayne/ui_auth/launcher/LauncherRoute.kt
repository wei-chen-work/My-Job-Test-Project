package com.wayne.ui_auth.launcher

sealed interface LauncherRoute {
    data object PermissionGuide : LauncherRoute
    data object Login : LauncherRoute
    data object Home : LauncherRoute
}