package com.wayne.ui_auth.login

import com.wayne.ui_auth.R
import com.wayne.common.log.Logger
import com.wayne.domain.usecase.LoginUseCase
import com.wayne.ui_common.base.BaseAlertSource
import com.wayne.ui_common.base.viewmodel.BaseFragmentViewModel
import com.wayne.ui_common.base.viewmodel.LoadingStrategy
import com.wayne.ui_common.alert.CustomAlertDialog
import com.wayne.ui_common.alert.FragmentAlert
import com.wayne.ui_common.model.DialogType
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.progress.Loader
import com.wayne.ui_common.snack.Snack
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** 登入導航事件（一次性） */
sealed interface LoginNavigationEvent {
    data object NavigateToHome : LoginNavigationEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    override val loader: Loader,
    override val snack: Snack,
    override val alert: FragmentAlert,
    private val loginUseCase: LoginUseCase,
) : BaseFragmentViewModel(loader, snack, alert){

    companion object {
        private const val TAG = "LoginViewModel"
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    /** 一次性導航事件，使用 Channel 確保只觸發一次 */
    private val _navigationEvent = Channel<LoginNavigationEvent>(Channel.BUFFERED)
    val navigationEvent = _navigationEvent.receiveAsFlow()

    /**************************************************Click*********************************************/

    fun attemptLogin() {
        val state = _uiState.value
        btnWithMessage(TextContent.Str(""),false)
        if (state.userId.isBlank() || state.password.isBlank()) {
            btnWithMessage(TextContent.Res(R.string.login_empty_message), true)
            return
        }
//        callLogin(state.userId, state.password)
        loginSuccess()
    }

    /*******************************************API******************************************************/

    private fun callLogin(userId: String, password: String) {
        launchNetwork(
            strategy = LoadingStrategy.SHOW_LOADING,
            loadingMsg = "登入中...",
            error = { loginFail() }
        ) {
            loginUseCase(userId, password)
            loginSuccess()
        }
    }

    /******************************************UiState******************************************************/

    fun onUserIdChanged(userId: String) {
        _uiState.update {
            it.copy(
                userId = userId,
                message = null,
                isLoginBtnEnabled = true
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                message = null,
                isLoginBtnEnabled = true
            )
        }
    }

    fun onEyeIconClick() {
        _uiState.update {
            it.copy(isPasswordVisible = !it.isPasswordVisible)
        }
    }

    private fun btnWithMessage(message: TextContent, btnEnable: Boolean){
        _uiState.update {
            it.copy(
                message = message,
                isLoginBtnEnabled = btnEnable
            )
        }
    }

    private fun loginSuccess(){
        Logger.d(TAG,"loginSuccess")
        _navigationEvent.trySend(LoginNavigationEvent.NavigateToHome)
    }

    private fun loginFail(){
        Logger.d(TAG,"loginFail")
        _uiState.update { it.copy(isLoginBtnEnabled = true) }
        alert.deliver(
            CustomAlertDialog.set(
                title = TextContent.Res(R.string.login_api_error_title),
                message = TextContent.Res(R.string.login_api_error_message),
                dialogType = DialogType.SINGLE,
                source = BaseAlertSource.NoAction
            )
        )
    }
}