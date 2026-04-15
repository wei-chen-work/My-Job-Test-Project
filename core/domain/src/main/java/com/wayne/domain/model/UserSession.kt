package com.wayne.domain.model

data class UserSession(
    val userId: String,
    val userName: String,
    val groupId: String,
    val token: String
)