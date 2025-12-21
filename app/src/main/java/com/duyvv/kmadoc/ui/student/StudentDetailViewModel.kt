
package com.duyvv.kmadoc.ui.student

import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.data.usecase.GetStudentInfoUseCase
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
    private val getStudentInfoUseCase: GetStudentInfoUseCase
) : BaseViewModel() {

    private val _studentState = MutableStateFlow<Student?>(null)
    val studentState = _studentState.asStateFlow()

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

    // Set dữ liệu ban đầu từ màn List truyền sang (để không bị trắng màn hình khi mới vào)
    fun setInitialData(student: Student) {
        _studentState.value = student
    }
}