package com.duyvv.kmadoc.ui.student.edit

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.ChangeStudentInfoRequest
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.data.repository.AuthRepository
import com.duyvv.kmadoc.data.usecase.ChangeStudentInfoUseCase
import com.duyvv.kmadoc.util.SharePreferenceExt
import com.duyvv.kmadoc.util.onEachError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditStudentViewModel @Inject constructor(
    private val changeStudentInfoUseCase: ChangeStudentInfoUseCase
) : BaseViewModel() {

    private var currentStudentId: String = ""

    val studentCode = MutableStateFlow("")
    val username = MutableStateFlow("")
    val birthPlace = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")
    val className = MutableStateFlow("")
    val gender = MutableStateFlow(1) // 0: Nam, 1: Nữ

    val isFormValid = combine(
        studentCode,
        username,
        birthPlace,
        phoneNumber,
        className
    ) { code, name, place, phone, clazz ->
        val isCodeValid = code.trim().isNotEmpty()
        val isNameValid = name.trim().isNotEmpty()
        val isClassValid = clazz.trim().isNotEmpty()
        val isPlaceValid = place.trim().isNotEmpty()
        val isPhoneValid = phone.trim().isNotEmpty() && phone.trim().length >= 10

        return@combine isCodeValid && isNameValid && isClassValid && isPlaceValid && isPhoneValid
    }

    fun initData(student: Student) {
        currentStudentId = student.studentId
        studentCode.value = student.studentCode
        username.value = student.username
        birthPlace.value = student.birthPlace
        phoneNumber.value = student.phoneNumber
        className.value = student.className
        gender.value = student.gender
    }

    fun updateStudent() {
        showLoading(true)

        // Tạo request
        val request = ChangeStudentInfoRequest(
            studentCode = studentCode.value.trim(),
            username = username.value.trim(),
            birthPlace = birthPlace.value.trim(),
            phoneNumber = phoneNumber.value.trim(),
            classX = className.value.trim(),
            gender = gender.value
        )

        changeStudentInfoUseCase.execute(
            studentId = currentStudentId,
            value = request
        ).onEachError {
            showLoading(false)
            showError(it)
        }.onEach {
            showLoading(false)
            sendEffect(EditStudentEffect.UpdateSuccess)
        }.launchIn(viewModelScopeExceptionHandler)
    }
}

sealed interface EditStudentEffect : MviEffect {
    object UpdateSuccess : EditStudentEffect
}