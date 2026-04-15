package com.wayne.ui_bluetooth.ui

import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PageBluetoothHostViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "PageBluetoothHostViewModel"
    }

}