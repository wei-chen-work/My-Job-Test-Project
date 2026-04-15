package com.wayne.common.log

import timber.log.Timber

object Logger {
    const val TAG = "TAG_"

    fun init(isDebug: Boolean) {
        if (isDebug) {
            Timber.plant(Timber.DebugTree())
        }
    }

    fun d(tag: String, s: String, vararg params: Any) =
        Timber.tag(TAG+tag).d(s, *params)

    fun d(tag: String, throwable: Throwable, vararg params: Any) =
        Timber.tag(TAG+tag).d(throwable, tag, params)

    fun i(tag: String, s: String, vararg params: Any) =
        Timber.tag(TAG+tag).i(s, params)

    fun i(tag: String, throwable: Throwable, vararg params: Any) =
        Timber.tag(TAG+tag).i(throwable, tag, params)

    fun w(tag: String, s: String, vararg params: Any) =
        Timber.tag(TAG+tag).w(s, params)

    fun w(tag: String, throwable: Throwable, vararg params: Any) =
        Timber.tag(TAG+tag).w(throwable, tag, params)

    fun e(tag: String, s: String, vararg params: Any) =
        Timber.tag(TAG+tag).e(s, params)

    fun e(tag: String, throwable: Throwable, vararg params: Any) =
        Timber.tag(TAG+tag).e(throwable, tag, params)

}