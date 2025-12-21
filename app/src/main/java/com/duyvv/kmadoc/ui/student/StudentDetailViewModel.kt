
package com.duyvv.kmadoc.ui.student

import android.util.Log
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.CheckLockStudentRequest
import com.duyvv.kmadoc.data.dto.request.LockStudentRequest
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.data.usecase.CheckLockStatusUseCase
import com.duyvv.kmadoc.data.usecase.GetStudentInfoUseCase
import com.duyvv.kmadoc.data.usecase.UpdateLockStatusUseCase
import com.duyvv.kmadoc.util.onEachError
import com.duyvv.kmadoc.util.toDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class StudentDetailViewModel @Inject constructor(
    private val getStudentInfoUseCase: GetStudentInfoUseCase,
    private val updateLockStatusUseCase: UpdateLockStatusUseCase,
    private val checkLockStatusUseCase: CheckLockStatusUseCase
) : BaseViewModel() {

    private val _studentState = MutableStateFlow<Student?>(null)
    val studentState = _studentState.asStateFlow()

    private val _studentLockStatus = MutableStateFlow<Boolean?>(null)
    val studentLockStatus = _studentLockStatus.asStateFlow()

    fun getStudentDetail(studentId: String) {
        showLoading(true)
        getStudentInfoUseCase.execute(
            value = studentId
        ).onEachError {
            showError(it)
            showLoading(false)
        }.onEach { result ->
            showLoading(false)
            _studentState.value = result.info?.toDomainModel()

        }.launchIn(viewModelScopeExceptionHandler)
    }

    fun setInitialData(student: Student) {
        _studentState.value = student
    }

    fun updateLockStatus(studentId: String, isLock: Boolean) {
        Log.d("TAG", "updateLockStatus: $isLock")
        val status = if (isLock) 0 else 1
        showLoading(true)
        updateLockStatusUseCase.execute(
            value = LockStudentRequest(
                studentId = studentId,
                status = status
            )
        ).onEachError {
            showError(it)
            showLoading(false)
        }.onEach {
            showLoading(false)
            sendEffect(StudentDetailEffect.UpdateLockStatusSuccess)
        }.launchIn(viewModelScopeExceptionHandler)
    }

    fun checkLockStatus() {
        studentState.value?.studentId?.let { it ->
            checkLockStatusUseCase.execute(
                value = CheckLockStudentRequest(
                    studentId = it
                )
            ).onEachError {
                showError(it)
                showLoading(false)
            }.onEach {
                showLoading(false)
                Log.d("TAG", "checkLockStatus: ${it.status}")
                _studentLockStatus.value = when (it.status) {
                    0 -> true
                    1 -> false
                    else -> null
                }
            }.launchIn(viewModelScopeExceptionHandler)
        }
    }
}

sealed interface StudentDetailEffect : MviEffect {
    object UpdateLockStatusSuccess : StudentDetailEffect
}