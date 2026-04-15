package com.wayne.network.interceptor

import com.wayne.network.utils.TokenProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/** Token 攔截器 */
class TokenInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.contains("/auth/login", true)) {
            return chain.proceed(request) // 登入 API 直接放行
        }

        val token = tokenProvider.currentToken()
        if (token.isBlank()) return chain.proceed(request)

        val authed = request.newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authed)
    }
}