package com.wayne.domain.repository

import com.wayne.domain.model.UserSession

interface AuthRepository {
    suspend fun basicLogin(userId: String, password: String): UserSession
}