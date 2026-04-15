package com.wayne.common.utils

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import java.io.Serializable

object DataUtils {
    fun < T : Parcelable> getParcelable(intent: Intent, key: String, clazz: Class<T>): T? = when {
        Build.VERSION.SDK_INT >= 33 -> intent.getParcelableExtra(key, clazz)
        else -> @Suppress("DEPRECATION") intent.getParcelableExtra(key)
    }

    fun < T : Parcelable> getParcelable(bundle: Bundle, key: String, clazz: Class<T>): T? = when {
        Build.VERSION.SDK_INT >= 33 -> bundle.getParcelable(key, clazz)
        else -> @Suppress("DEPRECATION") bundle.getParcelable(key)
    }

    fun <T : Parcelable> getParcelableList(intent: Intent, key: String, clazz: Class<T>): List<T> {
        return when {
            Build.VERSION.SDK_INT >= 33 -> intent.getParcelableArrayListExtra(key, clazz)
            else -> @Suppress("DEPRECATION") intent.getParcelableArrayListExtra(key)
        } ?: emptyList()
    }

    fun <T : Parcelable> getParcelableList(bundle: Bundle, key: String, clazz: Class<T>): List<T> {
        return when {
            Build.VERSION.SDK_INT >= 33 -> bundle.getParcelableArrayList(key, clazz)
            else -> @Suppress("DEPRECATION") bundle.getParcelableArrayList(key)
        } ?: emptyList()
    }

    fun <T : Serializable> getSerializable(intent: Intent, key: String, clazz: Class<T>): T? = when {
        Build.VERSION.SDK_INT >= 33 -> intent.getSerializableExtra(key, clazz)
        else -> @Suppress("DEPRECATION") intent.getSerializableExtra(key) as? T
    }

    fun <T : Serializable> getSerializable(bundle: Bundle, key: String, clazz: Class<T>): T? = when {
        Build.VERSION.SDK_INT >= 33 -> bundle.getSerializable(key, clazz)
        else -> @Suppress("DEPRECATION") bundle.getSerializable(key) as? T
    }
}