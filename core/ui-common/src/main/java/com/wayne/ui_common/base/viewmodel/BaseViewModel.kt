package com.wayne.ui_common.base.viewmodel

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wayne.common.log.Logger
import com.wayne.domain.model.error.AppError
import com.wayne.network.utils.toAppError
import com.wayne.ui_common.R
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import com.wayne.ui_common.snack.SnackBar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

/** 網路請求的載入策略 */
enum class LoadingStrategy {
    /** 顯示 Loading Dialog */
    SHOW_LOADING,
    /** 不顯示 Loading，但錯誤時仍顯示 SnackBar */
    NO_LOADING,
    /** 完全靜默，不顯示任何 UI 提示 */
    SILENT
}

abstract class BaseViewModel(
    open val loader: Loader,
    open val snack: Snack
) : ViewModel() {

    companion object {
        private const val TAG = "BaseViewModel"
    }

    /****************************************************************************************************/

    protected fun launchNetwork(
        strategy: LoadingStrategy = LoadingStrategy.SHOW_LOADING,
        loadingMsg: String? = null,
        error: suspend (AppError) -> Unit = {},
        block: suspend CoroutineScope.() -> Unit
    ): Job {
        if (strategy == LoadingStrategy.SHOW_LOADING) {
            loader.start(loadingMsg)
        }

        return viewModelScope.launch {
            try {
                block()
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                val appError = e.toAppError()
                if (strategy != LoadingStrategy.SILENT) {
                    handleNetworkError(appError)
                }
                error(appError)
                Logger.d(TAG, e)
            } finally {
                if (strategy == LoadingStrategy.SHOW_LOADING) {
                    loader.stop()
                }
            }
        }
    }

    private fun handleNetworkError(error: AppError) {
        val content: TextContent = when (error) {
            is AppError.RemoteConnection -> TextContent.Res(R.string.server_connection_error)
            is AppError.NetworkConnection -> TextContent.Res(R.string.no_internet_connection)
            is AppError.Forbidden -> TextContent.Res(R.string.permission_not_available)
            is AppError.BadRequest -> TextContent.Str(error.message)
            is AppError.NotFound -> TextContent.Str(error.message)
            is AppError.ServerInternal -> TextContent.Res(R.string.network_internal_error)
            is AppError.ServerUnavailable -> TextContent.Res(R.string.network_server_not_available)
            is AppError.Timeout -> TextContent.Res(R.string.network_server_connect_timeout)
            is AppError.Unknown -> TextContent.Res(R.string.something_went_wrong)
        }
        snack.deliver(SnackBar.show(content))
    }

    /****************************************************************************************************/

    protected suspend fun <T> withDb(block: suspend () -> T): T =
        try {
            block()
        } catch (e: SQLiteException) {
            Logger.d(TAG, "SQLiteException : $e")
            snack.deliver(SnackBar.show(TextContent.Str("資料庫存取失敗")))
            throw e
        } catch (e: IOException) {
            Logger.d(TAG, "IOException : $e")
            snack.deliver(SnackBar.show(TextContent.Str("磁碟空間不足或檔案系統唯讀")))
            throw e
        }
}