package com.wayne.ui_sensor.mapper

import android.hardware.Sensor
import com.wayne.domain.model.BatteryInfo
import com.wayne.domain.model.CameraInfo
import com.wayne.domain.model.CameraResolution
import com.wayne.domain.model.DeviceInfo
import com.wayne.domain.model.MemoryInfo
import com.wayne.domain.model.SensorDescriptor
import com.wayne.domain.model.SensorReading
import com.wayne.domain.model.StorageInfo
import com.wayne.ui_sensor.model.SensorInfoCardUiModel
import com.wayne.ui_sensor.model.SensorInfoUiModel
import com.wayne.ui_sensor.model.SensorSectionUiModel
import com.wayne.ui_sensor.ui.SensorUiState
import java.util.Locale

private val supportedSensorOrder = listOf(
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

fun SensorUiState.toUiModels(): List<SensorInfoUiModel> {
    val items = mutableListOf<SensorInfoUiModel>()

    val sensorCards = sensors
        .filter { it.type in supportedSensorOrder }
        .sortedBy { supportedSensorOrder.indexOf(it.type) }
        .map { descriptor ->
            descriptor.toSensorCard(sensorReadings[descriptor.type])
        }

    if (sensorCards.isNotEmpty()) {
        items += SensorSectionUiModel(
            id = "header_sensors",
            title = "Sensors"
        )
        items += sensorCards
    }

    if (cameras.isNotEmpty()) {
        items += SensorSectionUiModel(
            id = "header_cameras",
            title = "Camera"
        )
        items += cameras.mapIndexed { index, cameraInfo ->
            cameraInfo.toCameraCard(index)
        }
    }

    batteryInfo?.let { battery ->
        items += SensorSectionUiModel(
            id = "header_battery",
            title = "Battery"
        )
        items += battery.toBatteryCard()
    }

    val deviceCards = buildList {
        deviceInfo?.let { add(it.toDeviceCard()) }
        memoryInfo?.let { add(it.toMemoryCard()) }
        storageInfo?.let { add(it.toStorageCard()) }
    }

    if (deviceCards.isNotEmpty()) {
        items += SensorSectionUiModel(
            id = "header_device",
            title = "Device"
        )
        items += deviceCards
    }

    return items
}

private fun SensorDescriptor.toSensorCard(reading: SensorReading?): SensorInfoCardUiModel {
    val valueText = buildSensorValueText(type, reading)
    val details = buildList {
        add("Name: ${name.ifBlank { "Unknown" }}")
        add("Vendor: ${vendor.ifBlank { "Unknown" }}")
        add("Version: $version")
        add("Power consumption: ${powerMah.formatFloat(2)} mA")
        add("Resolution: ${resolution.formatFloat(4)}")
        add("Range: ${maximumRange.formatFloat(4)}")
        add("Wake up sensor: ${if (isWakeUpSensor) "Yes" else "No"}")
        add("Reporting mode: $reportingMode")
    }

    return SensorInfoCardUiModel(
        id = "sensor_$type",
        title = typeName,
        badgeText = null,
        valueText = valueText,
        detailText = details.joinToString(separator = "\n")
    )
}

private fun buildSensorValueText(
    sensorType: Int,
    reading: SensorReading?
): String {
    if (reading == null || reading.values.isEmpty()) {
        return "目前尚未取得即時數值"
    }

    val unit = sensorType.toSensorUnit()
    return when (sensorType) {
        Sensor.TYPE_LIGHT,
        Sensor.TYPE_PROXIMITY -> {
            "Value: ${reading.values.first().formatFloat(4)}$unit"
        }
        Sensor.TYPE_STEP_COUNTER -> {
            val steps = reading.values.firstOrNull()?.toInt() ?: 0
            "Value: $steps$unit"
        }
        else -> {
            reading.values.take(3)
                .mapIndexed { index, value ->
                    val axis = when (index) {
                        0 -> "X"
                        1 -> "Y"
                        else -> "Z"
                    }
                    "$axis: ${value.formatFloat(4)}$unit"
                }
                .joinToString(separator = "\n")
        }
    }
}

private fun Int.toSensorUnit(): String {
    return when (this) {
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_GRAVITY,
        Sensor.TYPE_LINEAR_ACCELERATION -> " m/s²"
        Sensor.TYPE_MAGNETIC_FIELD -> " μT"
        Sensor.TYPE_GYROSCOPE -> " rad/s"
        Sensor.TYPE_LIGHT -> " lx"
        Sensor.TYPE_PROXIMITY -> " cm"
        Sensor.TYPE_STEP_COUNTER -> " steps"
        else -> ""
    }
}

private fun CameraInfo.toCameraCard(index: Int): SensorInfoCardUiModel {
    val title = when (lensFacing) {
        "Back" -> "Back camera"
        "Front" -> "Front camera"
        "External" -> "External camera"
        else -> "Camera ${index + 1}"
    }

    val values = buildList {
        add("Picture resolution: ${jpegResolution.toResolutionText()}")
        add("Video resolution: ${videoResolution.toResolutionText()}")
    }

    val details = buildList {
        add("Facing: $lensFacing")
        add("Hardware level: $hardwareLevel")
        add("Sensor orientation: ${sensorOrientation}°")
        add("Flash available: ${if (flashAvailable) "Yes" else "No"}")
        if (focalLengths.isNotEmpty()) {
            add("Focal length: ${focalLengths.joinToString { it.formatFloat(2) }} mm")
        }
        if (apertures.isNotEmpty()) {
            add("Aperture: ${apertures.joinToString { "f/${it.formatFloat(1)}" }}")
        }
        if (capabilities.isNotEmpty()) {
            add("Capabilities: ${capabilities.joinToString()}")
        }
    }

    return SensorInfoCardUiModel(
        id = "camera_$cameraId",
        title = title,
        badgeText = lensFacing,
        valueText = values.joinToString(separator = "\n"),
        detailText = details.joinToString(separator = "\n")
    )
}

private fun BatteryInfo.toBatteryCard(): SensorInfoCardUiModel {
    val values = buildList {
        add("Temperature: ${temperatureCelsius?.let { "${it.formatFloat(1)} °C" } ?: "--"}")
        add("Level: ${if (levelPercent >= 0) "$levelPercent %" else "--"}")
        add("Voltage: ${if (voltageMv > 0) "$voltageMv mV" else "--"}")
    }

    val details = buildList {
        add("Status: $status")
        add("Health: $health")
        add("Charging: ${if (isCharging) "Yes" else "No"}")
        add("Charging source: $chargingSource")
        add("Technology: ${technology.ifBlank { "Unknown" }}")
    }

    return SensorInfoCardUiModel(
        id = "battery_info",
        title = "Battery",
        badgeText = null,
        valueText = values.joinToString(separator = "\n"),
        detailText = details.joinToString(separator = "\n")
    )
}

private fun DeviceInfo.toDeviceCard(): SensorInfoCardUiModel {
    val values = buildList {
        add("Model: $model")
        add("Manufacturer: $manufacturer")
        add("System: Android $androidVersion")
    }

    val details = buildList {
        add("Brand: $brand")
        add("Device: $device")
        add("Product: $product")
        add("Board: $board")
        add("Hardware: $hardware")
        add("API level: $sdkInt")
        if (!securityPatch.isNullOrBlank()) {
            add("Security patch: $securityPatch")
        }
        if (supportedAbis.isNotEmpty()) {
            add("ABI: ${supportedAbis.joinToString()}")
        }
    }

    return SensorInfoCardUiModel(
        id = "device_info",
        title = "System",
        badgeText = null,
        valueText = values.joinToString(separator = "\n"),
        detailText = details.joinToString(separator = "\n")
    )
}

private fun MemoryInfo.toMemoryCard(): SensorInfoCardUiModel {
    val values = buildList {
        add("Free: ${availableBytes.toReadableSize()}")
        add("Total: ${totalBytes.toReadableSize()}")
    }

    return SensorInfoCardUiModel(
        id = "memory_info",
        title = "RAM",
        badgeText = if (isLowMemory) "Low memory" else null,
        valueText = values.joinToString(separator = "\n"),
        detailText = "System low memory: ${if (isLowMemory) "Yes" else "No"}"
    )
}

private fun StorageInfo.toStorageCard(): SensorInfoCardUiModel {
    val values = buildList {
        add("Free: ${freeBytes.toReadableSize()}")
        add("Total: ${totalBytes.toReadableSize()}")
    }

    return SensorInfoCardUiModel(
        id = "storage_info",
        title = label,
        badgeText = null,
        valueText = values.joinToString(separator = "\n"),
        detailText = "Internal shared storage"
    )
}

private fun CameraResolution?.toResolutionText(): String {
    return this?.let {
        "${it.megapixels.formatFloat(1)} MP (${it.width}×${it.height})"
    } ?: "--"
}

private fun Float.formatFloat(digits: Int): String {
    return String.format(Locale.US, "%.${digits}f", this)
}

private fun Long.toReadableSize(): String {
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0

    return when {
        this >= gb.toLong() -> String.format(Locale.US, "%.2f GB", this / gb)
        this >= mb.toLong() -> String.format(Locale.US, "%.0f MB", this / mb)
        this >= kb.toLong() -> String.format(Locale.US, "%.0f KB", this / kb)
        else -> "$this B"
    }
}