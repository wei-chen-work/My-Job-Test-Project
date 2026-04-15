package com.wayne.network.request

import com.squareup.moshi.JsonClass
import com.wayne.network.utils.JsonField

@JsonClass(generateAdapter = true)
data class AuthRequest(
    @JsonField(name = "userIdentifier")
    val userId: String,
    @JsonField(name = "morse")
    val password: String,
)