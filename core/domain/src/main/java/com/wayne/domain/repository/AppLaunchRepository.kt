package com.wayne.domain.repository

/** App初次流程*/
interface AppLaunchRepository {
    suspend fun isFirstLaunch(): Boolean
    suspend fun markFirstLaunchHandled()
}