package com.wayne.network.utils

import com.wayne.domain.repository.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenProvider @Inject constructor(
    repo: SessionRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 在記憶體中維持最新 token；初始值為空字串 */
    private val cached = MutableStateFlow("")

    init {
        // 啟動時即收集，任何 DataStore 變動都會同步到 cached
        scope.launch {
            repo.accessTokenFlow().collect { token ->
                cached.value = token
            }
        }
    }

    /** Interceptor 可安全呼叫，無需 suspend */
    fun currentToken(): String = cached.value
}