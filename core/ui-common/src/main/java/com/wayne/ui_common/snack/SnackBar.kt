package com.wayne.ui_common.snack

import com.wayne.ui_common.model.TextContent

data class SnackBar(
    val content: TextContent
) {
    companion object {
        fun show(content: TextContent) = SnackBar(content)
    }
}