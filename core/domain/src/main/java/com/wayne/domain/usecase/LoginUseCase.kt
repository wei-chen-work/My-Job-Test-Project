package com.wayne.domain.usecase

import com.wayne.domain.repository.AuthRepository
import com.wayne.domain.repository.SessionRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepo: AuthRepository,
    private val sessionRepo: SessionRepository
) {
    suspend operator fun invoke(userId: String, password: String) {
        val session = authRepo.basicLogin(userId, password)
        sessionRepo.saveLoginSession(session)
    }
}