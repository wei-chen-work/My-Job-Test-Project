package com.wayne.network.response

import com.squareup.moshi.Json

/** Api 回傳的基礎 Data 樣式 */
data class ApiResponse<T>(
    @Json(name = "msg")
    val msg: String? = null,
    @Json(name = "data")
    val data: T? = null,
)