package com.wayne.ui_location.ui.locuslist

import com.wayne.domain.model.LocusRecord

data class LocusListUiState(
    val records: List<LocusRecord> = emptyList()
)