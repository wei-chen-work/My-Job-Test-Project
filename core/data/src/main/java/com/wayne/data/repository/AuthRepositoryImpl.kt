package com.wayne.data.repository

import com.wayne.domain.model.UserSession
import com.wayne.domain.repository.AuthRepository
import com.wayne.network.datasource.AuthRemoteDataSource
import com.wayne.network.request.AuthRequest
import com.wayne.network.utils.toUserSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource
) : AuthRepository {
    override suspend fun basicLogin(
        userId: String,
        password: String
    ): UserSession {
        val request = AuthRequest(
            userId = userId,
            password = password
        )

        val response = authRemoteDataSource.basicLogin(request)
        val authData = response.data ?: throw IllegalStateException("Login response data is null")

        return authData.toUserSession()
    }
}