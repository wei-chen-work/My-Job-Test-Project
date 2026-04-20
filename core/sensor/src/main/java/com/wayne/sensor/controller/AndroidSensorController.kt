package com.wayne.sensor.controller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidSensorController @Inject constructor(
    @ApplicationContext private val context: Context
) : SensorController {

    private val sensorManager: SensorManager by lazy {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    // 避免 sensorManager.registerListener 時，callback 跑到 Main
    private val sensorThread: HandlerThread by lazy {
        HandlerThread("SensorObserverThread").apply { start() }
    }

    private val sensorHandler: Handler by lazy {
        Handler(sensorThread.looper)
    }

    override fun getAvailableSensors(): List<SensorDescriptor> {
        return sensorManager.getSensorList(Sensor.TYPE_ALL)
            .map { sensor ->
                SensorDescriptor(
                    type = sensor.type,
                    typeName = sensor.type.toSensorTypeName(),
                    name = sensor.name.orEmpty(),
                    vendor = sensor.vendor.orEmpty(),
                    version = sensor.version,
                    powerMah = sensor.power,
                    resolution = sensor.resolution,
                    maximumRange = sensor.maximumRange,
                    minDelayMicros = sensor.minDelay,
                    isWakeUpSensor = sensor.isWakeUpSensor,
                    reportingMode = sensor.reportingMode.toReportingModeName(),
                    stringType = sensor.stringType.orEmpty()
                )
            }
            .sortedWith(compareBy<SensorDescriptor> { it.typeName }.thenBy { it.name })
    }

    override fun observeSensor(sensorType: Int, samplingPeriodUs: Int): Flow<SensorReading> = callbackFlow {
        val sensor = sensorManager.getDefaultSensor(sensorType)
        if (sensor == null) {
            close(IllegalArgumentException("找不到 type=$sensorType 的感測器"))
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(
                    SensorReading(
                        sensorType = event.sensor.type,
                        values = event.values.toList(),
                        accuracy = event.accuracy,
                        timestampNanos = event.timestamp
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = sensorManager.registerListener(listener, sensor, samplingPeriodUs, sensorHandler)
        if (!registered) {
            close(IllegalStateException("感測器監聽註冊失敗: ${sensor.name}"))
            return@callbackFlow
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.buffer(Channel.CONFLATED) // 只保留最新值
}

private fun Int.toSensorTypeName(): String {
    return when (this) {
        Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
        Sensor.TYPE_MAGNETIC_FIELD -> "Magnetic Field"
        Sensor.TYPE_GYROSCOPE -> "Gyroscope"
        Sensor.TYPE_LIGHT -> "Light"
        Sensor.TYPE_PROXIMITY -> "Proximity"
        Sensor.TYPE_GRAVITY -> "Gravity"
        Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Acceleration"
        Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"
        Sensor.TYPE_STEP_COUNTER -> "Step Counter"
        Sensor.TYPE_STEP_DETECTOR -> "Step Detector"
        Sensor.TYPE_RELATIVE_HUMIDITY -> "Relative Humidity"
        Sensor.TYPE_AMBIENT_TEMPERATURE -> "Ambient Temperature"
        Sensor.TYPE_PRESSURE -> "Pressure"
        Sensor.TYPE_HEART_RATE -> "Heart Rate"
        Sensor.TYPE_GAME_ROTATION_VECTOR -> "Game Rotation Vector"
        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "Geomagnetic Rotation Vector"
        Sensor.TYPE_SIGNIFICANT_MOTION -> "Significant Motion"
        else -> "Unknown($this)"
    }
}

private fun Int.toReportingModeName(): String {
    return when (this) {
        Sensor.REPORTING_MODE_CONTINUOUS -> "Continuous"
        Sensor.REPORTING_MODE_ON_CHANGE -> "On change"
        Sensor.REPORTING_MODE_ONE_SHOT -> "One shot"
        Sensor.REPORTING_MODE_SPECIAL_TRIGGER -> "Special trigger"
        else -> "Unknown"
    }
}