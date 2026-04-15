package com.wayne.ui_location.ui.locuslist

import androidx.lifecycle.viewModelScope
import com.wayne.domain.usecase.locus.DeleteLocusUseCase
import com.wayne.domain.usecase.locus.ObserveLocusListUseCase
import com.wayne.ui_location.R
import com.wayne.ui_common.alert.CustomAlertDialog
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.DialogType
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocusListViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val observeLocusListUseCase: ObserveLocusListUseCase,
    private val deleteLocusUseCase: DeleteLocusUseCase
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "ListViewModel"
    }

    val uiState: StateFlow<LocusListUiState> =
        observeLocusListUseCase()
            .map { records ->
                LocusListUiState(records = records)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = LocusListUiState()
            )

    /******************************************************************************************************/

    fun deleteLocus(locusId: String) {
        viewModelScope.launch {
            withDb {
                deleteLocusUseCase(locusId)
            }
            snack.deliver(SnackBar.show(TextContent.Str("已刪除該筆軌跡資料")))
        }
    }

    /******************************************************************************************************/

    fun showDeleteNotify(){
        alert.deliver(
            CustomAlertDialog.set(
                title = TextContent.Res(R.string.delete_title),
                message = TextContent.Res(R.string.delete_message),
                dialogType = DialogType.DOUBLE,
                source = LocusListAlertSource.Delete
            )
        )
    }
}