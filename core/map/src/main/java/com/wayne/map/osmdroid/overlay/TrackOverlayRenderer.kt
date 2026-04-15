package com.wayne.map.osmdroid.overlay

import android.content.Context
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.wayne.map.R
import com.wayne.map.model.MapTrackPoint
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class TrackOverlayRenderer(
    private val context: Context,
    private val mapView: MapView,
    private val overlay: FolderOverlay,
    private val options: Options = Options()
) {

    data class Options(
        @DrawableRes val startRes: Int = R.drawable.icon_map_point_start,
        @DrawableRes val midRes: Int = R.drawable.icon_map_point_normal,
        @DrawableRes val endRes: Int = R.drawable.icon_map_point_end,
        @DrawableRes val arrowRes: Int = R.drawable.icon_map_arrow,
        @DrawableRes val lastArrowRes: Int = R.drawable.icon_map_last_arrow,

        @ColorInt val lineColor: Int = android.graphics.Color.BLACK,
        val lineWidth: Float = 6f,

        val startAnchor: Anchor = Anchor.CENTER,
        val midAnchor: Anchor = Anchor.CENTER,
        val endAnchor: Anchor = Anchor.BOTTOM,
        val arrowAnchor: Anchor = Anchor.CENTER,

        val showArrow: Boolean = true,
        val showPointMarker: Boolean = true
    )

    enum class Anchor {
        CENTER,
        BOTTOM
    }

    fun render(points: List<MapTrackPoint>) {
        clear()

        if (points.isEmpty()) return

        val geoPoints = points.map { GeoPoint(it.latitude, it.longitude) }

        drawLine(geoPoints)

        if (options.showArrow) {
            drawArrows(geoPoints)
        }

        if (options.showPointMarker) {
            drawMarkers(points)
        }

        mapView.invalidate()
    }

    fun clear() {
        overlay.items.clear()
        mapView.invalidate()
    }

    private fun drawLine(geoPoints: List<GeoPoint>) {
        val polyline = Polyline().apply {
            setPoints(geoPoints)
            outlinePaint.apply {
                color = options.lineColor
                strokeWidth = options.lineWidth
                isAntiAlias = true
            }
        }
        overlay.add(polyline)
    }

    private fun drawMarkers(points: List<MapTrackPoint>) {
        points.forEachIndexed { index, point ->
            val (iconRes, anchor) = when (index) {
                0 -> options.startRes to options.startAnchor
                points.lastIndex -> options.endRes to options.endAnchor
                else -> options.midRes to options.midAnchor
            }

            overlay.add(createTrackMarker(point, iconRes, anchor))
        }
    }

    private fun createTrackMarker(
        point: MapTrackPoint,
        @DrawableRes iconRes: Int,
        anchor: Anchor
    ): Marker {
        return Marker(mapView).apply {
            position = GeoPoint(point.latitude, point.longitude)
            icon = ContextCompat.getDrawable(context, iconRes)

            when (anchor) {
                Anchor.CENTER -> setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                Anchor.BOTTOM -> setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }

            title = point.title
            infoWindow = null
        }
    }

    private fun drawArrows(points: List<GeoPoint>) {
        for (i in 0 until points.lastIndex) {
            val from = points[i]
            val to = points[i + 1]
            val isLastSegment = i == points.lastIndex - 1

            val iconRes = if (isLastSegment) options.lastArrowRes else options.arrowRes

            val marker = Marker(mapView).apply {
                position = to
                icon = ContextCompat.getDrawable(context, iconRes)
                isFlat = true

                rotation = normalizeDeg(-bearingDeg(from, to)) // 轉成目前 osmdroid marker 顯示所需的反向旋轉值(添加-號)

                when (options.arrowAnchor) {
                    Anchor.CENTER -> setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    Anchor.BOTTOM -> setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }

                infoWindow = null
            }

            overlay.add(marker)
        }
    }

    // 算出 from -> to 的地理方位角（北=0，順時針增加）
    private fun bearingDeg(from: GeoPoint, to: GeoPoint): Float {
        val phi1 = Math.toRadians(from.latitude)
        val phi2 = Math.toRadians(to.latitude)
        val lambda1 = Math.toRadians(from.longitude)
        val lambda2 = Math.toRadians(to.longitude)

        val y = sin(lambda2 - lambda1) * cos(phi2)
        val x = cos(phi1) * sin(phi2) -
                sin(phi1) * cos(phi2) * cos(lambda2 - lambda1)

        var theta = Math.toDegrees(atan2(y, x))
        if (theta < 0) theta += 360.0
        return theta.toFloat()
    }

    // 正規化到 0~360，避免負角度
    private fun normalizeDeg(value: Float): Float {
        var result = value % 360f
        if (result < 0f) result += 360f
        return result
    }
}