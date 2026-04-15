package com.wayne.network.interceptor

import com.wayne.network.utils.NetworkHelper
import com.wayne.network.utils.NoConnectivityException
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** 網路連線攔截器(先檢查是否有網路) */
@Singleton
class NetworkInterceptor @Inject constructor(
    private val networkHelper: NetworkHelper
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!networkHelper.isNetworkConnected())
            throw NoConnectivityException()
        return chain.proceed(chain.request())
    }
}