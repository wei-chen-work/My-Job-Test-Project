package com.wayne.network.request

import com.squareup.moshi.JsonClass
import com.wayne.domain.model.LocationPoint
import com.wayne.network.utils.JsonField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@JsonClass(generateAdapter = true)
data class UpLoadLocusRequest(
    @JsonField(name = "column[users_id]") // 使用者id
    val userId: String,
    @JsonField(name = "column[username]") // 使用者名稱
    val userName: String,
    @JsonField(name = "column[group_id]") // 群組id
    val groupId: Int,
    @JsonField(name = "column[license_plate_number]") // 車牌號碼
    val licensePlate: String,
    @JsonField(name = "column[inspection_date]") // 巡查日期
    val inspectionDate: String,
    @JsonField(name = "column[start_time]") // 開始巡查日期
    val startTime: String,
    @JsonField(name = "column[end_time]") // 結束巡查日期
    val endTime: String,
    @JsonField("column[trackpoints]")
    val locationList: List<TrackPoint>
)

@JsonClass(generateAdapter = true)
data class TrackPoint(
    @JsonField("longitude")
    val longitude: Double?,
    @JsonField("latitude")
    val latitude: Double?,
    @JsonField("tracked_time")
    val timestamp: String?
)

fun LocationPoint.toTrackPoint(): TrackPoint =
    TrackPoint(
        longitude = longitude,
        latitude = latitude,
        timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    )

fun List<LocationPoint>.toTrackPoints(): List<TrackPoint> =
    map { it.toTrackPoint() }