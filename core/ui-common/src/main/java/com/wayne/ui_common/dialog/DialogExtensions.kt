package com.wayne.ui_common.dialog

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.wayne.ui_common.alert.CustomAlertDialog

private const val ALERT_DIALOG_TAG = "AlertDialogFragment"
private const val PROGRESS_DIALOG_TAG = "ProgressDialogFragment"
private const val SELECT_MAP_TILE_DIALOG_TAG = "SelectMapTileDialogFragment"

fun AppCompatActivity.showCustomAlertDialog(alert: CustomAlertDialog) {
    if (supportFragmentManager.findFragmentByTag(ALERT_DIALOG_TAG) != null) return

    val dialog = AlertDialogFragment.newInstance(
        dialogData = alert.dialogData,
        sourceKey = alert.source.key
    )
    dialog.show(supportFragmentManager, ALERT_DIALOG_TAG)
}

fun Fragment.showCustomAlertDialog(alert: CustomAlertDialog) {
    if (childFragmentManager.findFragmentByTag(ALERT_DIALOG_TAG) != null) return

    val dialog = AlertDialogFragment.newInstance(
        dialogData = alert.dialogData,
        sourceKey = alert.source.key
    )
    dialog.show(childFragmentManager, ALERT_DIALOG_TAG)
}

fun AppCompatActivity.showLoadingDialog(message: String?): ProgressDialogFragment {
    val progressDialogFragment = ProgressDialogFragment.newInstance(message ?: "請稍後...")
    progressDialogFragment.showNow(supportFragmentManager, PROGRESS_DIALOG_TAG)
    return progressDialogFragment
}

fun Fragment.showSelectMapTileDialog() {
    if (childFragmentManager.findFragmentByTag(SELECT_MAP_TILE_DIALOG_TAG) != null) return
    SelectMapTileDialogFragment().show(childFragmentManager, SELECT_MAP_TILE_DIALOG_TAG)
}