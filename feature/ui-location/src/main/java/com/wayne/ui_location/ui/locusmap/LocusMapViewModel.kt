package com.wayne.ui_location.ui.locusmap

import androidx.lifecycle.viewModelScope
import com.wayne.domain.usecase.location.GetCurrentLocationUseCase
import com.wayne.domain.usecase.location.ObserveLocationsByLocusIdUseCase
import com.wayne.map.model.MapTileType
import com.wayne.map.model.MapTrackPoint
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface LocusUiEvent {
    data object ShowSelectMapDialog : LocusUiEvent
}

@HiltViewModel
class LocusMapViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val observeLocationsByLocusIdUseCase: ObserveLocationsByLocusIdUseCase
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "LocusMapViewModel"
    }

    private val _uiState = MutableStateFlow(LocusMapUiState())
    val uiState: StateFlow<LocusMapUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<LocusUiEvent>()
    val uiEvent: SharedFlow<LocusUiEvent> = _uiEvent.asSharedFlow()

    private var currentObservedLocusId: String? = null
    private var observeTrackJob: Job? = null

    /**************************************************Click*********************************************/

    fun clickStack() {
        viewModelScope.launch {
            _uiEvent.emit(LocusUiEvent.ShowSelectMapDialog)
        }
    }

    fun clickLocation() {
        viewModelScope.launch {
            val point = getCurrentLocationUseCase()
            if (point == null) {
                snack.deliver(SnackBar.show(TextContent.Str("目前無法取得定位，請確認定位權限與 GPS")))
                return@launch
            }
            moveToCurrentLocation(point.latitude to point.longitude)
        }
    }

    /******************************************UiState******************************************************/
    fun onMapTileTypeSelected(type: MapTileType) {
        _uiState.update { it.copy(mapTileType = type) }
    }

    fun moveToCurrentLocation(pair: Pair<Double, Double>) {
        _uiState.update { it.copy(currentLocation = pair) }
    }

    /*******************************************************************************************************/

    /** 之後應將一次性繪製與監聽持續繪製區分，並將持續繪製改為只繪製最新點位，避免每次都重新繪製整筆資料*/
    @OptIn(ExperimentalCoroutinesApi::class)
    fun trackByLocusId(locusId: String?) {
        if (currentObservedLocusId == locusId) return

        currentObservedLocusId = locusId
        observeTrackJob?.cancel()

        if (locusId.isNullOrBlank()) {
            _uiState.update { it.copy(trackPoints = emptyList()) }
            return
        }

        observeTrackJob = viewModelScope.launch {
            observeLocationsByLocusIdUseCase(locusId)
                .mapLatest { locations ->
                    withContext(Dispatchers.Default) { // 將點的轉換改至 Default，避免阻塞 Main
                        locations.map { point ->
                            MapTrackPoint(
                                latitude = point.latitude,
                                longitude = point.longitude
                            )
                        }
                    }
                }
                .collectLatest { trackPoints ->
                    _uiState.update { it.copy(trackPoints = trackPoints) }
                }
        }
    }
}