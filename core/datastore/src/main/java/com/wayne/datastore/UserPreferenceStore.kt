package com.wayne.datastore

import com.wayne.datastore.manager.PreferencesDataStoreManager
import com.wayne.datastore.manager.SecureDataStoreManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/** DataStore 功能 */
@Singleton
class UserPreferenceStore @Inject constructor(
    private val normal: PreferencesDataStoreManager,
    private val secure: SecureDataStoreManager
) {
    /* ------- 讀寫一般資料 ------- */
    suspend fun putString(key: String, value: String) = normal.putString(key, value)
    suspend fun getString(key: String, default: String = "") =
        normal.getString(key, default)

    suspend fun putBoolean(key: String, value: Boolean) = normal.putBoolean(key, value)
    suspend fun getBoolean(key: String, default: Boolean = false) =
        normal.getBoolean(key, default)

    suspend fun remove(key: String) = normal.remove(key)

    /***************************************************************************************************/

    /* ------- 讀寫加密資料 ------- */
    suspend fun putSecureString(key: String, value: String) = secure.putString(key, value)
    suspend fun getSecureString(key: String, default: String = "") =
        secure.getString(key, default)

    fun getSecureStringFlow(key: String): Flow<String> = secure.stringFlow(key)

    suspend fun removeSecure(key: String) = secure.remove(key)
}