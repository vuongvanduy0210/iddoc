package com.duyvv.kmadoc.ui.student

import androidx.lifecycle.viewModelScope
import com.duyvv.kmadoc.base.BaseViewModel
import com.duyvv.kmadoc.data.model.Student
import com.duyvv.kmadoc.data.usecase.GetListStudentUseCase
import com.duyvv.kmadoc.util.onEachError
import com.duyvv.kmadoc.util.toDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class StudentViewModel @Inject constructor(
    private val getListStudentUseCase: GetListStudentUseCase
) : BaseViewModel() {

    // StateFlow để Compose lắng nghe sự thay đổi UI
    private val _uiState = MutableStateFlow(StudentUiState())
    val uiState: StateFlow<StudentUiState> = _uiState.asStateFlow()

    init {
        getStudentList()
    }

    fun getStudentList() {
        showLoading(true)
        getListStudentUseCase.execute(null)
            .onEachError {
                showLoading(false)
                showError(it)
            }.onEach { result ->
                showLoading(false)
                _uiState.update { currentState ->
                    currentState.copy(
                        students = result.info?.map { it.toDomainModel() } ?: emptyList(),
                    )
                }
            }.launchIn(viewModelScope)
    }
}

data class StudentUiState(
    val students: List<Student> = emptyList(),
    val error: String? = null
)