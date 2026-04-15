package com.wayne.ui_location.ui.locuslist

import com.wayne.ui_common.base.AlertSource

sealed class LocusListAlertSource(
    override val key: String
) : AlertSource {
    data object Delete : LocusListAlertSource("delete_locus")
}