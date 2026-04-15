package com.wayne.ui_common.base

interface AlertSource {
    val key: String
}

sealed class BaseAlertSource(
    override val key: String
) : AlertSource {
    data object PermissionFail : BaseAlertSource("permission_fail")
    data object LocationServiceFail : BaseAlertSource("location_service_fail")
    data object NoAction : BaseAlertSource("no_action")
}