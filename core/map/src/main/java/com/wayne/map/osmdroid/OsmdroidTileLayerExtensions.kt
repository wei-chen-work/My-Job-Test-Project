package com.wayne.map.osmdroid

import com.wayne.map.osmdroid.tile.TileLayerSpec
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.MapTileIndex

/** osmdroid 專用擴充函式 */
fun TileLayerSpec.toOsmTileSource(): XYTileSource =
    object : XYTileSource(
        id, minZoom, maxZoom, tileSize, ".png", arrayOf("") /* 空字串佔位 */,
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String =
            urlTemplate
                .replace("{level}", MapTileIndex.getZoom(pMapTileIndex).toString())
                .replace("{row}",   MapTileIndex.getY(pMapTileIndex).toString())
                .replace("{col}",   MapTileIndex.getX(pMapTileIndex).toString())
                .replace("{subDomain}", subDomains.firstOrNull() ?: "")
    }