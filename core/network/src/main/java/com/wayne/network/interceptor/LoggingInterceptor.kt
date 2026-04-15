package com.wayne.network.interceptor

import android.content.Context
import android.content.pm.ApplicationInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoggingInterceptor @Inject constructor(
    @ApplicationContext private val context: Context
) : Interceptor {

    private val isDebug: Boolean
        get() = (context.applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private val delegate = HttpLoggingInterceptor().apply {
        // 敏感標頭打碼
        redactHeader("Authorization")
        redactHeader("Cookie")
        redactHeader("Set-Cookie")
    }

    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        delegate.level = if (isDebug) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
        return delegate.intercept(chain)
    }
}