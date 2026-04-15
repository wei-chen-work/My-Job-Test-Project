package com.wayne.ui_auth.login

import android.text.InputType
import com.wayne.ui_auth.R
import com.wayne.ui_common.model.TextContent

data class LoginUiState(
    val userId: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val message: TextContent? = null,
    val isLoginBtnEnabled: Boolean = true
){
    val passwordInputType: Int
        get() = if (isPasswordVisible) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

    val eyeIconRes: Int
        get() = if (isPasswordVisible) {
            R.drawable.icon_eye_open
        } else {
            R.drawable.icon_eye_close
        }
}