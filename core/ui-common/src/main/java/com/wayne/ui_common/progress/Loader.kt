package com.wayne.ui_common.progress

import com.wayne.common.log.Logger
import dagger.hilt.android.scopes.ActivityRetainedScoped
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

@ActivityRetainedScoped
class Loader @Inject constructor() {

    private val counter = AtomicInteger(0)
    private val _loading = MutableStateFlow(LoadingState(isLoading = false, message = null))
    val loading = _loading.asStateFlow()

    private fun log(tag: String, msg: String) {
        Logger.d("Loader_$tag", "counter=${counter.get()} | $msg")
    }

    fun start(message: String? = null) = counter.incrementAndGet().run  {
        log("start", "message=$message")
        _loading.value = LoadingState(isLoading = true, message = message)
    }

    fun updateMessage(message: String?) {
        if (counter.get() > 0) {
            _loading.value = LoadingState(isLoading = true, message = message)
        }
    }

    fun stop() = counter.decrementAndGet().run  {
        log("stop", "")
        if (this == 0) _loading.value = LoadingState(isLoading = false, message = null)
    }
}