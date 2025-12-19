package com.duyvv.kmadoc.ui.auth.signup

import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.OTPSignUpRequest
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.duyvv.kmadoc.data.dto.response.SignUpResponse
import com.duyvv.kmadoc.data.usecase.SendOTPSignUpUseCase
import com.duyvv.kmadoc.data.usecase.StudentSignUpUseCase
import com.duyvv.kmadoc.util.onEachError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val studentSignUpUseCase: StudentSignUpUseCase,
    private val sendOTPSignUpUseCase: SendOTPSignUpUseCase
) : BaseViewModel() {

    private val _userName = MutableStateFlow("")
    val userName = _userName.asStateFlow()

    private val _studentCode = MutableStateFlow("")
    val studentCode = _studentCode.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _gender = MutableStateFlow("Nam")
    val gender = _gender.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword = _confirmPassword.asStateFlow()

    // Cập nhật điều kiện validate
    val isValidInput = combine(
        userName, studentCode, password, confirmPassword, email
    ) { _ ->
        userName.value.isNotEmpty() &&
                studentCode.value.isNotEmpty() &&
                email.value.isNotEmpty() && // Kiểm tra email không rỗng
                password.value.length >= 6 &&
                confirmPassword.value.length >= 6
    }

    fun signUp() {
        if (password.value.trim() != confirmPassword.value.trim()) {
            showError(Throwable("Mật khẩu không trùng khớp"))
            return
        }
        showLoading(true)
        sendOTPSignUpUseCase.execute(
            OTPSignUpRequest(
                email = email.value.trim(),
                signUpRequest = SignUpRequest(
                    studentCode = studentCode.value.trim(),
                    password = password.value.trim(),
                    username = userName.value.trim(),
                    email = email.value.trim(),
                    gender = if (gender.value == "Nam") 1 else 0,
                ),
                type = 0
            )
        ).onEachError {
            showLoading(false)
            showError(it)
        }.onEach {
            showLoading(false)
            if (it.info?.status == 0) {
                sendEffect(SignUpEffect.NavigateToOtp)
            } else {
                showError(Throwable("Lỗi gửi OTP!"))
            }
        }.launchIn(viewModelScopeExceptionHandler)
    }

    fun updateUserName(name: String) {
        _userName.value = name
    }

    fun updateStudentCode(code: String) {
        _studentCode.value = code
    }

    // --- Hàm update mới ---
    fun updateEmail(mail: String) {
        _email.value = mail
    }

    fun updateGender(gen: String) {
        _gender.value = gen
    }

    fun updatePassword(pass: String) {
        _password.value = pass
    }

    fun updateConfirmPassword(pass: String) {
        _confirmPassword.value = pass
    }
}

sealed interface SignUpEffect : MviEffect {
    object NavigateToOtp : SignUpEffect
}