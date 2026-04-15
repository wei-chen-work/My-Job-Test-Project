package com.wayne.data.repository

import com.wayne.datastore.UserPreferenceStore
import com.wayne.domain.repository.AppLaunchRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLaunchRepositoryImpl @Inject constructor(
    private val userPreferenceStore: UserPreferenceStore
) : AppLaunchRepository {
    override suspend fun isFirstLaunch(): Boolean {
        return userPreferenceStore.getBoolean(
            key = IS_FIRST_LAUNCH,
            default = true
        )
    }

    override suspend fun markFirstLaunchHandled() {
        userPreferenceStore.putBoolean(
            key = IS_FIRST_LAUNCH,
            value = false
        )
    }

    companion object{
        const val IS_FIRST_LAUNCH = "is_first_launch"
    }
}