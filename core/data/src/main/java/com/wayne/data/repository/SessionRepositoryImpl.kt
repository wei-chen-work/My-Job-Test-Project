package com.wayne.data.repository

import com.wayne.datastore.UserPreferenceStore
import com.wayne.domain.model.UserSession
import com.wayne.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val userPreferenceStore: UserPreferenceStore
) : SessionRepository {
    override fun accessTokenFlow(): Flow<String> =
        userPreferenceStore.getSecureStringFlow(TOKEN)

    override suspend fun getAccessToken(): String =
        userPreferenceStore.getSecureString(TOKEN)

    override suspend fun saveLoginSession(session: UserSession) {
        userPreferenceStore.putSecureString(
            key = TOKEN,
            value = session.token
        )
        userPreferenceStore.putSecureString(
            key = USER_ID,
            value = session.userId
        )
        userPreferenceStore.putString(
            key = USER_NAME,
            value = session.userName
        )
        userPreferenceStore.putString(
            key = GROUP_ID,
            value = session.groupId
        )
    }

    override suspend fun clearSession() {
        userPreferenceStore.removeSecure(TOKEN)
        userPreferenceStore.removeSecure(USER_ID)
        userPreferenceStore.remove(USER_NAME)
        userPreferenceStore.remove(GROUP_ID)
    }

    companion object{
        const val TOKEN = "token"
        const val USER_ID = "userId"
        const val USER_NAME = "userName"
        const val GROUP_ID = "groupId"
    }
}