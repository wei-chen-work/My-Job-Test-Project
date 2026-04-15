package com.wayne.network.utils

import com.wayne.domain.model.UserSession
import com.wayne.network.response.AuthData

fun AuthData.toUserSession(): UserSession =
    UserSession(
        token = token.orEmpty(),
        userId = userId.orEmpty(),
        userName = userName.orEmpty(),
        groupId = groupId.orEmpty()
    )