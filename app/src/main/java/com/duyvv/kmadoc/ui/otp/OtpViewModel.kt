
package com.duyvv.kmadoc.ui.otp

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.ChangePassRequest
import com.duyvv.kmadoc.data.dto.request.OTPChangePassRequest
import com.duyvv.kmadoc.data.dto.request.OTPCheckRequest
import com.duyvv.kmadoc.data.dto.request.OTPSignUpRequest
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.duyvv.kmadoc.data.usecase.ChangePasswordParams
import com.duyvv.kmadoc.data.usecase.ChangePasswordUseCase
import com.duyvv.kmadoc.data.usecase.CheckOTPUseCase
import com.duyvv.kmadoc.data.usecase.SendOTPChangePassUseCase
import com.duyvv.kmadoc.data.usecase.SendOTPSignUpUseCase
import com.duyvv.kmadoc.data.usecase.StudentSignUpUseCase
import com.duyvv.kmadoc.util.onEachError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val sendOTPSignUpUseCase: SendOTPSignUpUseCase,
    private val sendOTPChangePassUseCase: SendOTPChangePassUseCase,
    private val studentSignUpUseCase: StudentSignUpUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val checkOTPUseCase: CheckOTPUseCase
) : BaseViewModel() {

    private val _otpCode = MutableStateFlow("")
    val otpCode = _otpCode.asStateFlow()

    private val _timer = MutableStateFlow(60)
    val timer = _timer.asStateFlow()

    private val _isResendEnabled = MutableStateFlow(false)
    val isResendEnabled = _isResendEnabled.asStateFlow()

    private var timerJob: Job? = null

    private var currentFlow: OtpFlowType = OtpFlowType.SIGN_UP

    private var cachedSignUpRequest: SignUpRequest? = null
    private var cachedResetRequest: OTPChangePassRequest? = null

    init {
        startTimer()
    }

    fun initSignUpData(request: SignUpRequest) {
        this.currentFlow = OtpFlowType.SIGN_UP
        this.cachedSignUpRequest = request
    }

    fun initResetPasswordData(request: OTPChangePassRequest) {
        this.currentFlow = OtpFlowType.RESET_PASSWORD
        this.cachedResetRequest = request
    }

    fun updateOtpCode(code: String) {
        if (code.length <= 6) {
            _otpCode.value = code
        }
    }

    fun verifyOtp(email: String) {
        val currentOtp = _otpCode.value.trim()
        if (currentOtp.length < 6) {
            showError(Throwable("Vui lòng nhập đủ 6 số"))
            return
        }

        showLoading(true)
        val otpType = if (currentFlow == OtpFlowType.SIGN_UP) 0 else 1
        checkOTPUseCase.execute(
            OTPCheckRequest(
                email = email,
                otp = currentOtp,
                type = otpType
            )
        ).onEachError {
            showLoading(false)
            showError(it)
        }.onEach { result ->
            val otpToken = result.info?.otpAuthToken
            if (otpToken.isNullOrEmpty()) {
                showLoading(false)
                showError(Throwable("Xác thực thất bại: Token không hợp lệ"))
                return@onEach
            }
            when (currentFlow) {
                OtpFlowType.SIGN_UP -> {
                    if (cachedSignUpRequest != null) {
                        performSignUp(cachedSignUpRequest!!, otpToken)
                    }
                }
                OtpFlowType.RESET_PASSWORD -> {
                    if (cachedResetRequest != null) {
                        performResetPassword(cachedResetRequest!!, otpToken)
                    }
                }
            }
        }.launchIn(viewModelScopeExceptionHandler)
    }

    private fun performSignUp(request: SignUpRequest, token: String) {
        studentSignUpUseCase.execute(request, token)
            .onEachError {
                showLoading(false)
                showError(it)
            }
            .onEach {
                showLoading(false)
                sendEffect(OTPEffect.SignUpSuccess)
            }
            .launchIn(viewModelScopeExceptionHandler)
    }

    private fun performResetPassword(request: OTPChangePassRequest, token: String) {
        val params = ChangePasswordParams(request.changePassRequest!!, token)
        changePasswordUseCase.execute(params)
            .onEachError {
                showLoading(false)
                showError(it)
            }
            .onEach {
                showLoading(false)
                sendEffect(OTPEffect.ChangePassSuccess)
            }
            .launchIn(viewModelScopeExceptionHandler)
    }

    private fun requestOtpChangePass() {
        val request = cachedResetRequest ?: return
        val otpRequest = OTPChangePassRequest(
            email = request.email,
            type = 1,
            changePassRequest = request.changePassRequest!!
        )
        sendOTPChangePassUseCase.execute(otpRequest)
            .onEachError {
                showError(it)
            }
            .launchIn(viewModelScopeExceptionHandler)
        startTimer()
    }

    // Gửi OTP cho luồng Sign Up (nếu người dùng bấm Gửi lại)
    private fun requestOtpSignUp(email: String) {
        val request = cachedSignUpRequest ?: return

        val otpRequest = OTPSignUpRequest(
            email = email,
            type = 0,
            signUpRequest = request // Đây là SignUpRequest
        )

        sendOTPSignUpUseCase.execute(otpRequest)
            .onEachError { showError(it) }
            .launchIn(viewModelScopeExceptionHandler)

        startTimer()
    }

    fun resendOtp(email: String) {
        if (currentFlow == OtpFlowType.SIGN_UP) {
            requestOtpSignUp(email)
        } else {
            requestOtpChangePass()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        _isResendEnabled.value = false
        _timer.value = 60
        timerJob = viewModelScope.launch {
            while (_timer.value > 0) {
                delay(1000)
                _timer.value -= 1
            }
            _isResendEnabled.value = true
        }
    }
}

sealed interface OTPEffect : MviEffect {
    object SignUpSuccess : OTPEffect
    object ChangePassSuccess : OTPEffect
}