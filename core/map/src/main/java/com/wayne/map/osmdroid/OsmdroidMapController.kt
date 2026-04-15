package com.wayne.map.osmdroid

import android.content.Context
import com.wayne.map.model.MapTileType
import com.wayne.map.osmdroid.tile.TileCatalog
import org.osmdroid.config.Configuration
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay

class OsmdroidMapController(
    private val context: Context,
    private val mapView: MapView
) {
    companion object {
        private const val DEFAULT_LAT = 22.992250 // 台南市政府座標
        private const val DEFAULT_LNG = 120.185052
        private const val DEFAULT_ZOOM = 19.0
        private const val PREFS_MAP = "osmdroid_map_prefs"
    }

    val trackLayer = FolderOverlay().apply { name = "track" }
    val markerLayer = FolderOverlay().apply { name = "marker" }
    val currentLocationLayer = FolderOverlay().apply { name = "current_location" }

    private var currentTileType: MapTileType? = null

    fun init() {
        val mapPrefs = context.getSharedPreferences(PREFS_MAP, Context.MODE_PRIVATE)
        Configuration.getInstance().load(context, mapPrefs)

        if (!mapView.overlays.contains(trackLayer)) {
            mapView.overlays.add(trackLayer)
        }
        if (!mapView.overlays.contains(markerLayer)) {
            mapView.overlays.add(markerLayer)
        }
        if (!mapView.overlays.contains(currentLocationLayer)) {
            mapView.overlays.add(currentLocationLayer)
        }

        val taiwanBounds = BoundingBox(21.80, 122.15, 25.40, 119.95) // 台灣邊界
        mapView.setScrollableAreaLimitDouble(taiwanBounds)
        mapView.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        mapView.setUseDataConnection(true)
        mapView.setMultiTouchControls(true)
        mapView.setDestroyMode(false)

        mapView.controller.setZoom(DEFAULT_ZOOM)
        mapView.controller.setCenter(GeoPoint(DEFAULT_LAT, DEFAULT_LNG))

        setTileType(MapTileType.NORMAL)
    }

    fun setTileType(type: MapTileType) {
        if (currentTileType == type) return
        currentTileType = type

        val spec = when (type) {
            MapTileType.NORMAL -> TileCatalog.NLSC_EMAP
            MapTileType.PHOTO -> TileCatalog.NLSC_PHOTO
        }

        mapView.setTileSource(spec.toOsmTileSource())
        mapView.minZoomLevel = spec.minZoom.toDouble()
        mapView.maxZoomLevel = spec.maxZoom.toDouble() - 0.5
        mapView.invalidate()
    }

    fun moveTo(lat: Double, lng: Double, zoom: Double? = null) {
        mapView.controller.setCenter(GeoPoint(lat, lng))
        zoom?.let { mapView.controller.setZoom(it) }
        mapView.invalidate()
    }

    fun zoomToPoints(points: List<GeoPoint>, padding: Int = 80) {
        if (points.isEmpty()) return
        val box = BoundingBox.fromGeoPointsSafe(points)
        mapView.zoomToBoundingBox(box, true, padding)
        mapView.invalidate()
    }

    fun clearAllLayers() {
        trackLayer.items.clear()
        markerLayer.items.clear()
        currentLocationLayer.items.clear()
        mapView.invalidate()
    }

    fun onResume() = mapView.onResume()

    fun onPause() = mapView.onPause()

    fun release() {
        clearAllLayers()
        mapView.onDetach()
    }
}