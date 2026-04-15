package com.wayne.map.osmdroid.tile

data class TileLayerSpec(
    val id: String,
    val urlTemplate: String,
    val subDomains: List<String> = listOf(""), // 空字串表示沒有子網域
    val minZoom: Int = 0,
    val maxZoom: Int = 21,
    val tileSize: Int = 256
)