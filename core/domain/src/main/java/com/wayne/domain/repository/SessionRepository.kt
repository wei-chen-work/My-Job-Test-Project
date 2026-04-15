package com.wayne.domain.repository

import com.wayne.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

/** 登入狀態*/
interface SessionRepository {
    fun accessTokenFlow(): Flow<String>
    suspend fun getAccessToken(): String
    suspend fun saveLoginSession(session: UserSession)
    suspend fun clearSession()
}