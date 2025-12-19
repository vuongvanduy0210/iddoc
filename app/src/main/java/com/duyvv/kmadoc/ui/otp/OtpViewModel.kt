// File: com/duyvv/kmadoc/ui/otp/OtpViewModel.kt

package com.duyvv.kmadoc.ui.otp

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.OTPCheckRequest
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.duyvv.kmadoc.data.usecase.CheckOTPUseCase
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
    private val studentSignUpUseCase: StudentSignUpUseCase,
    private val checkOTPUseCase: CheckOTPUseCase
) : BaseViewModel() {

    private val _otpCode = MutableStateFlow("")
    val otpCode = _otpCode.asStateFlow()

    private val _timer = MutableStateFlow(60)
    val timer = _timer.asStateFlow()

    private val _isResendEnabled = MutableStateFlow(false)
    val isResendEnabled = _isResendEnabled.asStateFlow()

    private var timerJob: Job? = null

    private var cachedSignUpRequest: SignUpRequest? = null

    init {
        startTimer()
    }

    // Hàm này được gọi từ Fragment khi nhận dữ liệu arguments
    fun setSignUpData(request: SignUpRequest) {
        this.cachedSignUpRequest = request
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

        // BƯỚC 1: CHECK OTP
        checkOTPUseCase.execute(
            OTPCheckRequest(
                email = cachedSignUpRequest?.email,
                otp = currentOtp,
                type = 0
            )
        ).onEachError {
            showLoading(false)
            showError(it)
        }.onEach { result ->
            val otpToken = result.info?.otpAuthToken
            if (!otpToken.isNullOrEmpty() && cachedSignUpRequest != null) {
                performSignUp(cachedSignUpRequest!!, otpToken)
            } else {
                showLoading(false)
                showError(Throwable("Xác thực thất bại: Không tìm thấy Token hoặc dữ liệu đăng ký"))
            }
        }.launchIn(viewModelScopeExceptionHandler)
    }

    private fun performSignUp(request: SignUpRequest, token: String) {
        studentSignUpUseCase.execute(request, token)
            .onEachError {
                showLoading(false)
                showError(it)
            }
            .onEach { result ->
                showLoading(false)
                sendEffect(OTPEffect.SignUpSuccess)
            }
            .launchIn(viewModelScopeExceptionHandler)
    }

    fun resendOtp(email: String) {
        // Logic gửi lại OTP (giữ nguyên hoặc implement thêm API call)

        viewModelScope.launch {
            startTimer()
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
}