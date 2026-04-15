package com.wayne.network.datasource

import com.wayne.network.api.auth.AuthApi
import com.wayne.network.request.AuthRequest
import com.wayne.network.utils.toStringMap
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val authApi: AuthApi,
) {
    suspend fun basicLogin(request: AuthRequest) =
        authApi.basicLogin(request.toStringMap())
}