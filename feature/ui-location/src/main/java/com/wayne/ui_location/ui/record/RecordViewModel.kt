package com.wayne.ui_location.ui.record

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.wayne.common.log.Logger
import com.wayne.common.record.RecordingStateHolder
import com.wayne.domain.model.LocationPoint
import com.wayne.domain.usecase.location.ObserveLocationUpdatesUseCase
import com.wayne.domain.usecase.location.SaveLocationsUseCase
import com.wayne.domain.usecase.locus.CreateLocusUseCase
import com.wayne.domain.usecase.locus.FinishLocusUseCase
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class RecordViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val recordingStateHolder: RecordingStateHolder,
    private val observeLocationUpdatesUseCase: ObserveLocationUpdatesUseCase,
    private val saveLocationsUseCase: SaveLocationsUseCase,
    private val createLocusUseCase: CreateLocusUseCase,
    private val finishLocusUseCase: FinishLocusUseCase
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "RecordViewModel"
        private const val FIRST_FIX_TIMEOUT_MS = 20_000L // 第一筆座標最長等待時間-20s
        private const val TIMER_REFRESH_MS = 16L // 計時器刷新-16ms
    }

    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()

    private var currentLocusId: String? = null
    private var lastPointTimestamp: Long? = null
    private var timerJob: Job? = null
    private var locationJob: Job? = null

    private var baseNanos: Long = 0L
    private var accumulatedNanos: Long = 0L

    /**************************************************Click*********************************************/

    fun onStartClick() {
        Logger.d(TAG,"onStartClick")
        val state = _uiState.value
        if (state.isStarting || state.isRunning) return
        if (state.licensePlate.isBlank()) return

        _uiState.update { it.copy(isStarting = true) }
        recordingStateHolder.onStartRequested()
        loader.start("等待座標回應")

        startRecord()
    }

    fun onStopClick() {
        Logger.d(TAG,"onStopClick")
        if (!_uiState.value.isRunning) return

        viewModelScope.launch {
            loader.start("資料處理中…")
            try {
                stopRecord()
            } finally {
                loader.stop()
            }
        }
    }

    /******************************************UiState******************************************************/

    fun onLicensePlateChanged(value: String) {
        _uiState.update { it.copy(licensePlate = value) }
    }

    /*******************************************************************************************************/

    private fun startRecord() { //開始記錄
        Logger.d(TAG,"startRecord")
        locationJob?.cancel()

        locationJob = viewModelScope.launch recordJob@{
            var hasFirstFix = false

            val timeoutJob = launch {
                delay(FIRST_FIX_TIMEOUT_MS)
                if (!hasFirstFix) {
                    loader.stop()
                    _uiState.update { it.copy(isStarting = false) }
                    recordingStateHolder.onStartTimeoutOrFailed()
                    snack.deliver(SnackBar.Companion.show(TextContent.Str("定位逾時，請檢查定位服務或定位權限")))
                    this@recordJob.cancel()
                }
            }

            try {
                observeLocationUpdatesUseCase(intervalMillis = 1000L).collect { point ->
                    if (!hasFirstFix) { // 尚未拿到初始座標
                        hasFirstFix = true
                        timeoutJob.cancel()

                        onFirstFixArrived(point)
                    } else {
                        val locusId = currentLocusId ?: return@collect
                        appendPoint(point.copy(locusId = locusId))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                loader.stop()
                recordingStateHolder.onStartTimeoutOrFailed()

                timerJob?.cancel()
                timerJob = null

                currentLocusId = null
                lastPointTimestamp = null
                accumulatedNanos = 0L
                baseNanos = 0L

                _uiState.update {
                    it.copy(
                        isStarting = false,
                        isRunning = false,
                        currentLocusId = null,
                        formattedTime = RecordUiState.ZERO_TIME
                    )
                }
                snack.deliver(SnackBar.show(TextContent.Str("定位紀錄失敗")))
            }
        }
    }

    private suspend fun stopRecord() {  //結束紀錄
        Logger.d(TAG,"stopRecord")
        _uiState.update { it.copy(isRunning = false, isStarting = false) }
        recordingStateHolder.onRecordingStopped()

        locationJob?.cancelAndJoin()
        locationJob = null

        timerJob?.cancelAndJoin()
        timerJob = null

        currentLocusId?.let { locusId ->
            withDb {
                Logger.d(TAG,"finishLocusUseCase")
                finishLocusUseCase(
                    locusId = locusId,
                    endTime = lastPointTimestamp ?: System.currentTimeMillis()
                )
            }
        }

        currentLocusId = null
        lastPointTimestamp = null
        accumulatedNanos = 0L
        baseNanos = 0L

        _uiState.update {
            it.copy(
                isStarting = false,
                isRunning = false,
                currentLocusId = null,
                formattedTime = RecordUiState.ZERO_TIME
            )
        }
    }

    /*******************************************************************************************************/

    private suspend fun onFirstFixArrived(firstPoint: LocationPoint) { // 初始座標GET
        Logger.d(TAG,"onFirstFixArrived")
        val locusId = UUID.randomUUID().toString()
        currentLocusId = locusId
        lastPointTimestamp = firstPoint.timestamp

        // 先建立主表 LocusEntity
        withDb {
            Logger.d(TAG,"createLocusUseCase")
            createLocusUseCase(
                locusId = locusId,
                licensePlate = _uiState.value.licensePlate,
                startTime = firstPoint.timestamp
            )
        }

        _uiState.update {
            it.copy(
                isStarting = false,
                isRunning = true,
                formattedTime = RecordUiState.ZERO_TIME,
                currentLocusId = locusId
            )
        }
        recordingStateHolder.onRecordingStarted(locusId)

        accumulatedNanos = 0L
        baseNanos = SystemClock.elapsedRealtimeNanos()

        appendPoint(firstPoint.copy(locusId = locusId))
        startTimer()
        loader.stop()
    }

    private fun startTimer() { // 開始計時
        timerJob?.cancel()
        timerJob = viewModelScope.launch(Dispatchers.Main.immediate) {
            while (_uiState.value.isRunning) {
                val now = SystemClock.elapsedRealtimeNanos()
                val elapsedMillis = (accumulatedNanos + (now - baseNanos)) / 1_000_000L
                _uiState.update { it.copy(formattedTime = formatMillis(elapsedMillis)) }
                delay(TIMER_REFRESH_MS)
            }
        }
    }

    private suspend fun appendPoint(point: LocationPoint) { // 座標紀錄
        lastPointTimestamp = point.timestamp
        withDb {
            saveLocationsUseCase(listOf(point))
        }
    }

    private fun formatMillis(totalMillis: Long): String {
        val hours = totalMillis / 3_600_000
        val minutes = (totalMillis % 3_600_000) / 60_000
        val seconds = (totalMillis % 60_000) / 1_000
        val millis = totalMillis % 1_000
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis)
    }

    /*******************************************************************************************************/

    override fun onCleared() {
        timerJob?.cancel()
        locationJob?.cancel()
        recordingStateHolder.onRecordingStopped()
        super.onCleared()
    }
}