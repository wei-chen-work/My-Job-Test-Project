package com.wayne.domain.model.error

sealed class AppError(
    open val message: String = "Something went wrong"
) {
    /** 無網路連線 */
    data object NetworkConnection : AppError("No internet connection")

    /** 遠端連線失敗（502 / 連線中斷） */
    data object RemoteConnection : AppError("Remote connection error")

    /** 連線逾時 */
    data object Timeout : AppError("Connection timeout")

    /** 伺服器內部錯誤 (500) */
    data object ServerInternal : AppError("Internal server error")

    /** 伺服器不可用 (503) */
    data object ServerUnavailable : AppError("Server unavailable")

    /** 權限不足 (403) */
    data object Forbidden : AppError("Permission denied")

    /** 請求錯誤 (400)，帶有伺服器回傳的訊息 */
    data class BadRequest(override val message: String) : AppError(message)

    /** 找不到資源 (404)，帶有伺服器回傳的訊息 */
    data class NotFound(override val message: String) : AppError(message)

    /** 未知錯誤 */
    data class Unknown(override val message: String = "Something went wrong") : AppError(message)
}