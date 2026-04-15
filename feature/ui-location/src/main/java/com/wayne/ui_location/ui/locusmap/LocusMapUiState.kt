package com.wayne.ui_location.ui.locusmap

import com.wayne.map.model.MapTileType
import com.wayne.map.model.MapTrackPoint

data class LocusMapUiState(
    val mapTileType: MapTileType = MapTileType.NORMAL,
    val trackPoints: List<MapTrackPoint> = emptyList(),
    val currentLocation: Pair<Double, Double>? = null
)