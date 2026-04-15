package com.wayne.datastore.manager

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

/** 未加密 DataStore */
class PreferencesDataStoreManager(
    private val dataStore: DataStore<Preferences>
) {
    suspend fun putString(key: String, value: String) {
        dataStore.edit { it[stringPreferencesKey(key)] = value }
    }

    suspend fun getString(key: String, default: String = ""): String =
        dataStore.data.first()[stringPreferencesKey(key)] ?: default

    suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { it[booleanPreferencesKey(key)] = value }
    }

    suspend fun getBoolean(key: String, default: Boolean = false): Boolean =
        dataStore.data.first()[booleanPreferencesKey(key)] ?: default

    suspend fun remove(key: String) {
        dataStore.edit { it.remove(stringPreferencesKey(key)) }
    }
}