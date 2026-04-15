package com.wayne.ui_common.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DialogData(
    val title: TextContent,
    val message: TextContent,
    val type: DialogType,
    val isCancelable: Boolean,
    val leftBtnText: TextContent,
    val rightBtnText: TextContent,
    val leftBtnTextColor: Int,
    val rightBtnTextColor: Int
) : Parcelable