package com.duyvv.kmadoc.ui.changeuserinfo.changeinfo

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.data.dto.request.ChangeAdminInfoRequest
import com.duyvv.kmadoc.data.dto.request.ChangeStudentInfoRequest
import com.duyvv.kmadoc.data.usecase.ChangeAdminInfoUseCase
import com.duyvv.kmadoc.data.usecase.ChangeStudentInfoUseCase
import com.duyvv.kmadoc.data.usecase.GetAdminInfoUseCase
import com.duyvv.kmadoc.data.usecase.GetStudentInfoUseCase
import com.duyvv.kmadoc.ui.changeuserinfo.ChangeInfoContract
import com.duyvv.kmadoc.util.SharePreferenceExt
import com.duyvv.kmadoc.util.onEachError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class ChangeInfoViewModel @Inject constructor(
    private val changeStudentInfoUseCase: ChangeStudentInfoUseCase,
    private val changeAdminInfoUseCase: ChangeAdminInfoUseCase,
    private val getStudentInfoUseCase: GetStudentInfoUseCase,
    private val getAdminInfoUseCase: GetAdminInfoUseCase
) : BaseViewModel() {

    // --- Common Fields ---
    private val _userName = MutableStateFlow(SharePreferenceExt.userInfo.username)
    val userName = _userName.asStateFlow()

    private val _userInfo = MutableStateFlow("") // StudentCode (SV) hoặc Email (Admin)
    val userInfo = _userInfo.asStateFlow()

    // --- Student Only Fields ---
    val birthPlace = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")
    val className = MutableStateFlow("")
    val gender = MutableStateFlow(1) // 1: Nam, 0: Nữ

    // --- Validation ---
    val isFormValid = combine(
        _userInfo, _userName, birthPlace, phoneNumber, className
    ) { info, name, place, phone, clazz ->
        if (SharePreferenceExt.isAdminAccount) {
            // Admin chỉ cần check Email và Tên
            info.isNotBlank() && name.isNotBlank()
        } else {
            // Student check full trường
            info.isNotBlank() && name.isNotBlank() &&
                    place.isNotBlank() && clazz.isNotBlank() &&
                    phone.trim().length >= 10
        }
    }

    // --- Setters ---
    fun updateUserName(name: String) { _userName.value = name }
    fun updateUserInfo(info: String) { _userInfo.value = info } // Code or Email

    // --- Get Data ---
    fun getStudentInfo() {
        showLoading(true)
        val studentId = SharePreferenceExt.userInfo.userId
        getStudentInfoUseCase.execute(studentId).onEachError {
            showLoading(false)
            showError(it)
        }.onEach {
            showLoading(false)
            val info = it.info
            if (info != null) {
                _userInfo.value = info.studentCode ?: ""
                _userName.value = info.username ?: ""
                birthPlace.value = info.birthPlace ?: ""
                phoneNumber.value = info.phoneNumber ?: ""
                className.value = info.className ?: ""
                gender.value = info.gender ?: 1
            }
            sendEffect(ChangeInfoContract.ChangeInfoEffect.GetStudentInfoSuccess)
        }.launchIn(viewModelScopeExceptionHandler)
    }

    fun getAdminInfo() {
        showLoading(true)
        val adminId = SharePreferenceExt.userInfo.userId
        getAdminInfoUseCase.execute(adminId).onEachError {
            showLoading(false)
            showError(it)
        }.onEach {
            showLoading(false)
            _userInfo.value = it.info?.email ?: ""
            _userName.value = it.info?.username ?: ""
            sendEffect(ChangeInfoContract.ChangeInfoEffect.GetAdminInfoSuccess)
        }.launchIn(viewModelScopeExceptionHandler)
    }

    // --- Update Data ---
    fun updateStudentInfo(studentId: String) {
        showLoading(true)
        val request = ChangeStudentInfoRequest(
            studentCode = _userInfo.value,
            username = _userName.value,
            birthPlace = birthPlace.value,
            phoneNumber = phoneNumber.value,
            className = className.value,
            gender = gender.value
        )

        changeStudentInfoUseCase.execute(studentId, request)
            .onEachError {
                showLoading(false)
                showError(it)
            }.onEach {
                showLoading(false)
                sendEffect(ChangeInfoContract.ChangeInfoEffect.ChangeInfoSuccess)
            }.launchIn(viewModelScopeExceptionHandler)
    }

    fun updateAdminInfo(adminId: String) {
        showLoading(true)
        changeAdminInfoUseCase.execute(
            adminId,
            ChangeAdminInfoRequest(email = _userInfo.value, username = _userName.value)
        ).onEachError {
            showLoading(false)
            showError(it)
        }.onEach {
            showLoading(false)
            sendEffect(ChangeInfoContract.ChangeInfoEffect.ChangeInfoSuccess)
        }.launchIn(viewModelScopeExceptionHandler)
    }
}