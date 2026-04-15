package com.wayne.jobTest.ui.main

import com.wayne.ui_common.alert.ActivityAlert
import com.wayne.ui_common.base.viewmodel.BaseActivityViewModel
import com.wayne.common.record.RecordingStateHolder
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.jobTest.R
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: ActivityAlert,
    private val recordingStateHolder: RecordingStateHolder
) : BaseActivityViewModel(loader, snack, alert){
    fun shouldBlockDrawerNavigation(targetItemId: Int): Boolean {
        val state = recordingStateHolder.state.value
        val isBlockedTarget = targetItemId == R.id.bluetooth_nav_graph ||
                targetItemId == R.id.sensor_nav_graph

        return isBlockedTarget && state.isBusyRecording
    }

    fun showRecordingBlockMessage() {
        snack.deliver(SnackBar.show(TextContent.Str("座標紀錄中，請先結束後再切換頁面")))
    }
}