package com.wayne.network.response

import com.squareup.moshi.Json

data class LocusData (
    @Json(name = "id")
    val id: String? = null
)