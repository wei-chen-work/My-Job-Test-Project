package com.wayne.map.osmdroid.tile

object TileCatalog {
    /** Google 預設子網域 */
    private val G_SUB = listOf("0", "1", "2", "3")

    val GOOGLE_VECTOR = TileLayerSpec(
        id = "GOOGLE_VECTOR",
        urlTemplate = "https://mt{subDomain}.google.com/vt/lyrs=m@158000000&hl=zh-TW&gl=TW&x={col}&y={row}&z={level}",
        subDomains = G_SUB, minZoom = 3, maxZoom = 21
    )
    val GOOGLE_IMAGE = TileLayerSpec(
        id = "GOOGLE_IMAGE",
        urlTemplate =  "https://mt{subDomain}.google.com/vt/lyrs=s&hl=zh-TW&gl=TW&x={col}&y={row}&z={level}",
        subDomains = G_SUB, minZoom = 3, maxZoom = 21
    )
    val GOOGLE_TERRAIN = TileLayerSpec(
        id = "GOOGLE_TERRAIN",
        urlTemplate = "https://mt{subDomain}.google.cn/vt/lyrs=t@131,r@227000000&hl=zh-TW&gl=TW&x={col}&y={row}&z={level}",
        subDomains = G_SUB, minZoom = 3, maxZoom = 21
    )
    val GOOGLE_ANNOTATION = TileLayerSpec(
        id = "GOOGLE_ANNOTATION",
        urlTemplate = "https://mt{subDomain}.google.com/vt/imgtp=png32&lyrs=h@169000000&hl=zh-TW&gl=TW&x={col}&y={row}&z={level}",
        subDomains = G_SUB, minZoom = 3, maxZoom = 21
    )

    val NLSC_EMAP = TileLayerSpec(
        id = "NLSC_EMAP",
        urlTemplate = "https://wmts.nlsc.gov.tw/wmts/EMAP/default/EPSG:3857/{level}/{row}/{col}.png",
        minZoom = 12, maxZoom = 30
    )

    val NLSC_PHOTO = TileLayerSpec(
        id = "NLSC_PHOTO",
        urlTemplate = "https://wmts.nlsc.gov.tw/wmts/PHOTO2/default/EPSG:3857/{level}/{row}/{col}.png",
        minZoom = 12, maxZoom = 21
    )
}