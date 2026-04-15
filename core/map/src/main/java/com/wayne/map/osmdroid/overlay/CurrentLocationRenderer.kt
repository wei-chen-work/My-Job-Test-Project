package com.wayne.map.osmdroid.overlay

import androidx.core.content.ContextCompat
import com.wayne.map.R
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay
import org.osmdroid.views.overlay.Marker

class CurrentLocationRenderer(
    private val mapView: MapView,
    private val overlay: FolderOverlay
) {
    fun render(latitude: Double, longitude: Double) {
        clear()

        val marker = Marker(mapView).apply {
            position = GeoPoint(latitude, longitude)
            icon = ContextCompat.getDrawable(mapView.context, R.drawable.icon_map_current_location)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            infoWindow = null
        }

        overlay.add(marker)
        mapView.invalidate()
    }

    fun clear() {
        overlay.items.clear()
        mapView.invalidate()
    }
}