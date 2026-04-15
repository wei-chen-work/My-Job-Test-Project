package com.wayne.datastore.di

import android.content.Context
import com.wayne.datastore.manager.CryptoManager
import com.wayne.datastore.manager.DataStoreProvider
import com.wayne.datastore.manager.PreferencesDataStoreManager
import com.wayne.datastore.manager.SecureDataStoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    private const val PREFS_APP = "AppPrefs"
    private const val PREFS_AUTH = "AuthPrefs"

    @Provides
    @Singleton
    fun providePreferencesDataStoreManager(
        @ApplicationContext context: Context
    ): PreferencesDataStoreManager =
        PreferencesDataStoreManager(DataStoreProvider.get(context, PREFS_APP))

    @Provides
    @Singleton
    fun provideSecureDataStoreManager(
        @ApplicationContext context: Context,
        cryptoManager: CryptoManager
    ): SecureDataStoreManager =
        SecureDataStoreManager(DataStoreProvider.get(context, PREFS_AUTH), cryptoManager)
}