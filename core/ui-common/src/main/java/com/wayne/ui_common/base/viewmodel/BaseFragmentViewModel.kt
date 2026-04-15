package com.wayne.ui_common.base.viewmodel

import com.wayne.ui_common.R
import com.wayne.ui_common.base.BaseAlertSource
import com.wayne.ui_common.alert.CustomAlertDialog
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.model.DialogType
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack

abstract class BaseFragmentViewModel(
    override val loader: Loader,
    override val snack: Snack,
    open val alert: FragmentAlert
) : BaseViewModel(loader, snack) {
    fun showPermissionFailNotify(message: String){
        alert.deliver(
            CustomAlertDialog.set(
                title = TextContent.Res(R.string.permission_fail_title),
                message = TextContent.Str(message),
                dialogType = DialogType.DOUBLE,
                leftBtnText = TextContent.Res(R.string.btn_text_setting),
                rightBtnText = TextContent.Res(R.string.btn_text_ok),
                source = BaseAlertSource.PermissionFail,
            )
        )
    }
}