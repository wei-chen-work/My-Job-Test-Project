package com.wayne.datastore.manager

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** DataStore(官方推薦-取代 SharedPreferences) */
object DataStoreProvider {

    private val stores: MutableMap<String, DataStore<Preferences>> = mutableMapOf()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun get(context: Context, fileName: String): DataStore<Preferences> =
        stores.getOrPut(fileName) {
            PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                scope = scope
            ) {
                // 實際存放路徑：/data/data/<package>/files/datastore/<fileName>.preferences_pb
                context.preferencesDataStoreFile("$fileName.preferences_pb")
            }
        }
}