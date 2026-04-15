package com.wayne.ui_common.model

import android.os.Parcelable
import androidx.annotation.StringRes
import kotlinx.parcelize.Parcelize

@Parcelize
sealed class TextContent : Parcelable {
    @Parcelize
    data class Res(@StringRes val resId: Int) : TextContent()

    @Parcelize
    data class Str(val text: String) : TextContent()
}