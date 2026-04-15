package com.wayne.ui_common.progress

data class LoadingState(
    val isLoading: Boolean,
    val message: String? = null
)