package com.wayne.ui_sensor.ui

import android.hardware.Sensor
import androidx.lifecycle.viewModelScope
import com.wayne.domain.usecase.battery.GetBatteryInfoUseCase
import com.wayne.domain.usecase.camera.GetCameraInfosUseCase
import com.wayne.domain.usecase.device.GetDeviceInfoUseCase
import com.wayne.domain.usecase.device.GetMemoryInfoUseCase
import com.wayne.domain.usecase.device.GetStorageInfoUseCase
import com.wayne.domain.usecase.sensor.GetAvailableSensorsUseCase
import com.wayne.domain.usecase.sensor.ObserveSensorReadingsUseCase
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SensorViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val getAvailableSensorsUseCase: GetAvailableSensorsUseCase,
    private val observeSensorReadingsUseCase: ObserveSensorReadingsUseCase,
    private val getCameraInfosUseCase: GetCameraInfosUseCase,
    private val getBatteryInfoUseCase: GetBatteryInfoUseCase,
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
    private val getMemoryInfoUseCase: GetMemoryInfoUseCase,
    private val getStorageInfoUseCase: GetStorageInfoUseCase
) : BaseFragmentViewModel(loader, snack, alert) {

    companion object {
        private const val TAG = "SensorViewModel"
        private val SUPPORTED_SENSOR_TYPES = setOf(
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_MAGNETIC_FIELD,
            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_LIGHT,
            Sensor.TYPE_PROXIMITY,
            Sensor.TYPE_GRAVITY,
            Sensor.TYPE_LINEAR_ACCELERATION,
            Sensor.TYPE_ROTATION_VECTOR,
            Sensor.TYPE_STEP_COUNTER
        )
        private const val SENSOR_SAMPLING_PERIOD_US = 500_000
    }

    private val _uiState = MutableStateFlow(SensorUiState())
    val uiState = _uiState.asStateFlow()

    private val sensorObserveJobs = mutableMapOf<Int, Job>()

    init {
        loadDiagnostics()
    }

    fun loadDiagnostics() {
        stopObserveSensors()
        viewModelScope.launch {
            _uiState.update { it.copy(dashboard = it.dashboard.copy(isLoading = true)) }

            runCatching {
                withContext(Dispatchers.Default) {
                    DashboardState(
                        sensors = getAvailableSensorsUseCase(),
                        cameras = getCameraInfosUseCase(),
                        batteryInfo = getBatteryInfoUseCase(),
                        deviceInfo = getDeviceInfoUseCase(),
                        memoryInfo = getMemoryInfoUseCase(),
                        storageInfo = getStorageInfoUseCase(),
                        isLoading = false
                    )
                }
            }.onSuccess { dashboard  ->
                _uiState.update { it.copy(dashboard = dashboard) }
                startObserveSensors(dashboard.sensors)
            }.onFailure { throwable ->
                _uiState.update { it.copy(dashboard = it.dashboard.copy(isLoading = false)) }
                snack.deliver(SnackBar.show(TextContent.Str(throwable.message ?: "讀取裝置資訊失敗")))
            }
        }
    }

    private fun startObserveSensors(sensors: List<com.wayne.domain.model.SensorDescriptor>) {
        stopObserveSensors()

        sensors
            .map { it.type }
            .filter { it in SUPPORTED_SENSOR_TYPES }
            .distinct()
            .forEach { sensorType ->
                sensorObserveJobs[sensorType] = viewModelScope.launch(Dispatchers.Default) {
                    observeSensorReadingsUseCase(sensorType, SENSOR_SAMPLING_PERIOD_US)
                        .conflate()
                        .catch {
                            // 某些裝置雖然列得出感測器，但實際監聽可能失敗，這裡直接忽略即可。
                        }
                        .collect { reading ->
                            _uiState.update { state ->
                                state.copy(
                                    readings = state.readings + (reading.sensorType to reading)
                                )
                            }
                        }
                }
            }
    }

    private fun stopObserveSensors() {
        sensorObserveJobs.values.forEach { it.cancel() }
        sensorObserveJobs.clear()
    }

    override fun onCleared() {
        stopObserveSensors()
        super.onCleared()
    }
}