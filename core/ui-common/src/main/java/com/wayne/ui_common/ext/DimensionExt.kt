package com.wayne.ui_common.ext

import android.content.res.Resources
import android.util.TypedValue

fun Int.dpToPx(resources: Resources): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this.toFloat(),
        resources.displayMetrics
    ).toInt()
}