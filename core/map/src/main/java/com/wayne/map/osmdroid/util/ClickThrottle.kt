package com.wayne.map.osmdroid.util

import android.os.SystemClock

class ClickThrottle(
    private val intervalMs: Long = 1000L
) {
    private var lastClickTime = 0L

    fun canClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val canClick = now - lastClickTime > intervalMs
        if (canClick) lastClickTime = now
        return canClick
    }
}