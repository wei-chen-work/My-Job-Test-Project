package com.wayne.ui_common.snack

import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@ActivityRetainedScoped
class Snack @Inject constructor(){

    private val _message = MutableSharedFlow<SnackBar>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val message = _message.asSharedFlow()

    fun deliver(message: SnackBar) {
        _message.tryEmit(message)
    }
}