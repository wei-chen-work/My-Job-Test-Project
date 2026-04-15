package com.wayne.datastore.manager

import android.content.Context
import android.util.Base64
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AesGcmKeyManager
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** 加密 */
@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val aead: Aead

    init {
        // 啟用所有 AEAD 演算法
        AeadConfig.register()

        val keysetHandle: KeysetHandle = AndroidKeysetManager.Builder()
            .withKeyTemplate(AesGcmKeyManager.aes256GcmTemplate())
            .withSharedPref(
                context,
                KEYSET_NAME,
                // 存放 KeySet 的 SharedPreferences 名稱
                PREF_FILE
            )
            .withMasterKeyUri(MASTER_KEY_URI) // 由 Jetpack Security 產生並存入 KeyStore
            .build()
            .keysetHandle

        aead = keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    fun encrypt(plainText: String): String =
        Base64.encodeToString(
            aead.encrypt(plainText.toByteArray(), ASSOCIATED_DATA),
            Base64.NO_WRAP
        )

    fun decrypt(cipherText: String): String =
        try {
            val bytes = aead.decrypt(Base64.decode(cipherText, Base64.NO_WRAP), ASSOCIATED_DATA)
            String(bytes)
        } catch (e: Exception) {
            ""
        }

    companion object {
        private const val PREF_FILE = "secure_prefs"
        private const val KEYSET_NAME = "secure_data_store_keyset"
        private const val MASTER_KEY_URI = "android-keystore://data_store_master_key"
        private val ASSOCIATED_DATA = byteArrayOf()  // 可放版本號等額外資訊
    }
}