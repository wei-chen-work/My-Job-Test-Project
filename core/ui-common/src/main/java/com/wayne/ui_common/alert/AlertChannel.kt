package com.wayne.ui_common.alert

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

open class AlertChannel {
    private val _dialog = MutableSharedFlow<CustomAlertDialog>(
        extraBufferCapacity = 1
    )
    val dialog = _dialog.asSharedFlow()

    fun deliver(alert: CustomAlertDialog) {
        _dialog.tryEmit(alert)
    }
}