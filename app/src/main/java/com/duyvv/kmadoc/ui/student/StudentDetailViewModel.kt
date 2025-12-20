// File: com/duyvv/kmadoc/ui/student/StudentDetailViewModel.kt

package com.duyvv.kmadoc.ui.student

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.data.repository.AuthRepository
import com.duyvv.kmadoc.data.usecase.GetStudentInfoUseCase
import com.duyvv.kmadoc.util.onEachError
import com.duyvv.kmadoc.util.toDomainModel // Giả sử bạn có hàm map này hoặc tự map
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

    // Hàm gọi API lấy chi tiết sinh viên mới nhất
    fun getStudentDetail(studentId: String) {
        showLoading(true)
        getStudentInfoUseCase.execute(
            value = studentId
        ).onEachError {
            showError(it)
            showLoading(false)
        }.onEach { result ->
            showLoading(false)
//            _studentState.value = result.info.

        }.launchIn(viewModelScopeExceptionHandler)
        showLoading(true)
    }

    // Set dữ liệu ban đầu từ màn List truyền sang (để không bị trắng màn hình khi mới vào)
    fun setInitialData(student: Student) {
        _studentState.value = student
    }
}