package com.wayne.datastore.manager

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** 加密 DataStore */
class SecureDataStoreManager(
    private val dataStore: DataStore<Preferences>,
    private val crypto: CryptoManager
) {
    suspend fun putString(key: String, plain: String) {
        val enc = crypto.encrypt(plain)
        dataStore.edit { it[stringPreferencesKey(key)] = enc }
    }

    suspend fun getString(key: String, default: String = ""): String =
        dataStore.data.first()[stringPreferencesKey(key)]
            ?.let { crypto.decrypt(it) }
            .takeUnless { it.isNullOrEmpty() } ?: default

    suspend fun remove(key: String) {
        dataStore.edit { it.remove(stringPreferencesKey(key)) }
    }

    fun stringFlow(key: String, default: String = ""): Flow<String> {
        val prefKey = stringPreferencesKey(key)
        return dataStore.data.map { prefs ->
            prefs[prefKey]?.let(crypto::decrypt) ?: default
        }
    }
}