package com.wayne.ui_common.base.viewmodel

import com.wayne.ui_common.alert.ActivityAlert
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack

abstract class BaseActivityViewModel(
    override val loader: Loader,
    override val snack: Snack,
    open val alert: ActivityAlert
) : BaseViewModel(loader, snack)