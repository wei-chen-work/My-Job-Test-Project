package com.wayne.ui_common.alert

import com.wayne.ui_common.R
import com.wayne.ui_common.base.AlertSource
import com.wayne.ui_common.model.DialogData
import com.wayne.ui_common.model.DialogType
import com.wayne.ui_common.model.TextContent

data class CustomAlertDialog(
    val dialogData: DialogData,
    val source: AlertSource
) {
    companion object {
        fun set(
            title: TextContent,
            message: TextContent,
            source: AlertSource,
            dialogType: DialogType,
            isCancelable: Boolean = true,
            leftBtnText: TextContent = TextContent.Res(R.string.btn_text_cancel),
            rightBtnText: TextContent = TextContent.Res(R.string.btn_text_confirm),
            leftBtnTextColor: Int = R.color.color_blue_1,
            rightBtnTextColor: Int = R.color.color_blue_1
        ): CustomAlertDialog {
            val dialogData = DialogData(
                title = title,
                message = message,
                type = dialogType,
                isCancelable = isCancelable,
                leftBtnText = leftBtnText,
                rightBtnText = rightBtnText,
                leftBtnTextColor = leftBtnTextColor,
                rightBtnTextColor = rightBtnTextColor
            )
            return CustomAlertDialog(dialogData, source)
        }
    }
}