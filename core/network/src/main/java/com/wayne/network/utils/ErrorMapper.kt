package com.wayne.network.utils

import com.wayne.domain.model.error.AppError
import com.wayne.network.response.ApiErrorResponse

/** ApiErrorResponse → Domain AppError 的映射 */
fun ApiErrorResponse.toAppError(): AppError {
    return when (status) {
        ApiErrorResponse.Status.NETWORK_CONNECTION_ERROR -> AppError.NetworkConnection
        ApiErrorResponse.Status.REMOTE_CONNECTION_ERROR,
        ApiErrorResponse.Status.HTTP_BAD_GATEWAY -> AppError.RemoteConnection
        ApiErrorResponse.Status.CONNECTION_TIMEOUT -> AppError.Timeout
        ApiErrorResponse.Status.HTTP_INTERNAL_ERROR -> AppError.ServerInternal
        ApiErrorResponse.Status.HTTP_UNAVAILABLE -> AppError.ServerUnavailable
        ApiErrorResponse.Status.HTTP_FORBIDDEN -> AppError.Forbidden
        ApiErrorResponse.Status.HTTP_BAD_REQUEST -> AppError.BadRequest(message)
        ApiErrorResponse.Status.HTTP_NOT_FOUND -> AppError.NotFound(message)
        ApiErrorResponse.Status.UNKNOWN -> AppError.Unknown(message)
    }
}

/** Throwable → Domain AppError 的便利轉換 */
fun Throwable.toAppError(): AppError {
    return this.toApiErrorResponse().toAppError()
}