package com.duyvv.kmadoc.data.repository

import com.duyvv.kmadoc.data.dto.request.BaseCreateFormRequest
import com.duyvv.kmadoc.data.dto.request.ChangeAdminInfoRequest
import com.duyvv.kmadoc.data.dto.request.ChangeStudentInfoRequest
import com.duyvv.kmadoc.data.dto.request.CheckLockStudentRequest
import com.duyvv.kmadoc.data.dto.request.GetListFormRequest
import com.duyvv.kmadoc.data.dto.request.LockStudentRequest
import com.duyvv.kmadoc.data.dto.request.OTPChangePassRequest
import com.duyvv.kmadoc.data.dto.request.OTPCheckRequest
import com.duyvv.kmadoc.data.dto.request.OTPSignUpRequest
import com.duyvv.kmadoc.data.dto.request.StatisticsRequest
import com.duyvv.kmadoc.data.dto.request.UpdateStatusFormRequest
import com.duyvv.kmadoc.data.dto.request.UploadFormRequest
import com.duyvv.kmadoc.data.dto.response.AdminInfoResponse
import com.duyvv.kmadoc.data.dto.response.BaseCRUDFormResponse
import com.duyvv.kmadoc.data.dto.response.CheckLockStatusResponse
import com.duyvv.kmadoc.data.dto.response.CountFormsResponse
import com.duyvv.kmadoc.data.dto.response.CreateFormResponse
import com.duyvv.kmadoc.data.dto.response.FormTypesResponse
import com.duyvv.kmadoc.data.dto.response.ListFormResponse
import com.duyvv.kmadoc.data.dto.response.LockStudentResponse
import com.duyvv.kmadoc.data.dto.response.OTPResponse
import com.duyvv.kmadoc.data.dto.response.SignUpResponse
import com.duyvv.kmadoc.data.dto.response.StatisticsResponse
import com.duyvv.kmadoc.data.dto.response.StudentInfoResponse
import com.duyvv.kmadoc.data.dto.response.StudentResponse
import com.duyvv.kmadoc.data.dto.response.UpdateStatusFormResponse
import com.duyvv.kmadoc.data.remote.service.FormManagementService
import com.duyvv.kmadoc.data.usecase.ChangePasswordParams
import com.duyvv.kmadoc.util.DEFAULT_ERROR_MESSAGE
import com.duyvv.kmadoc.util.logd
import javax.inject.Inject
import javax.inject.Provider

interface FormManagementRepository {
    suspend fun changeStudentInfo(
        studentId: String,
        request: ChangeStudentInfoRequest
    ): Result<SignUpResponse>

    suspend fun changeAdminInfo(
        studentId: String,
        request: ChangeAdminInfoRequest
    ): Result<SignUpResponse>

    suspend fun getStudentInfo(studentId: String): Result<StudentInfoResponse>

    suspend fun getAdminInfo(adminId: String): Result<AdminInfoResponse>

    suspend fun changePass(request: ChangePasswordParams): Result<SignUpResponse>
    suspend fun createForm(
        studentId: String = "",
        categoryId: String = "",
        body: BaseCreateFormRequest
    ): Result<CreateFormResponse>

    suspend fun getFormTypes(): Result<FormTypesResponse>

    suspend fun getListForm(
        studentId: String?,
        categoryId: String?,
        request: GetListFormRequest
    ): Result<ListFormResponse>

    suspend fun updateStatusForm(
        formId: String,
        request: UpdateStatusFormRequest
    ): Result<UpdateStatusFormResponse>

    suspend fun uploadForm(
        adminId: String,
        request: UploadFormRequest
    ): Result<BaseCRUDFormResponse>

    suspend fun updateForm(
        formId: String,
        request: BaseCreateFormRequest
    ): Result<BaseCRUDFormResponse>

    suspend fun deleteForm(formId: String): Result<BaseCRUDFormResponse>

    suspend fun getStatisticsForm(request: StatisticsRequest): Result<StatisticsResponse>

    suspend fun countForms(): Result<CountFormsResponse>
    suspend fun getListStudents(): Result<StudentResponse>

    suspend fun sendOTPSignUp(request: OTPSignUpRequest): Result<OTPResponse>
    suspend fun checkOTP(request: OTPCheckRequest): Result<OTPResponse>
    suspend fun sendOTPChangePass(request: OTPChangePassRequest): Result<OTPResponse>
    suspend fun updateLockStatus(request: LockStudentRequest): Result<LockStudentResponse>
    suspend fun checkLockStatus(request: CheckLockStudentRequest): Result<CheckLockStatusResponse>
}

class FormManagementRepositoryImpl @Inject constructor(
    private val serviceProvider: Provider<FormManagementService>
) : FormManagementRepository {
    private fun service(): FormManagementService = serviceProvider.get()

    override suspend fun changeStudentInfo(
        studentId: String,
        request: ChangeStudentInfoRequest
    ): Result<SignUpResponse> {
        return runCatching {
            service().changeStudentInfo(studentId, request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun changeAdminInfo(
        adminId: String,
        request: ChangeAdminInfoRequest
    ): Result<SignUpResponse> {
        return runCatching {
            service().changeAdminInfo(adminId, request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getStudentInfo(studentId: String): Result<StudentInfoResponse> {
        return runCatching {
            service().getStudentInfo(studentId)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getAdminInfo(adminId: String): Result<AdminInfoResponse> {
        return runCatching {
            service().getAdminInfo(adminId)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun changePass(request: ChangePasswordParams): Result<SignUpResponse> {
        return runCatching {
            service().changePassword(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun createForm(
        studentId: String,
        categoryId: String,
        body: BaseCreateFormRequest
    ): Result<CreateFormResponse> {
        return runCatching {
            service().createForm(studentId, categoryId, body)
        }.mapCatching { response ->
            if (response.message == "Successfull") {
                response
            } else {
                throw Exception(response.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getFormTypes(): Result<FormTypesResponse> {
        return runCatching {
            service().getFormTypes()
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getListForm(
        studentId: String?,
        categoryId: String?,
        request: GetListFormRequest
    ): Result<ListFormResponse> {
        return runCatching {
            service().getListForm(studentId, categoryId, request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun updateStatusForm(
        formId: String,
        request: UpdateStatusFormRequest
    ): Result<UpdateStatusFormResponse> {
        return runCatching {
            service().updateStatusForm(
                formId = formId,
                request = request
            )
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun uploadForm(
        adminId: String,
        request: UploadFormRequest
    ): Result<BaseCRUDFormResponse> {
        return runCatching {
            service().uploadForm(adminId, request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun updateForm(
        formId: String,
        request: BaseCreateFormRequest
    ): Result<BaseCRUDFormResponse> {
        return runCatching {
            service().updateForm(formId, request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun deleteForm(formId: String): Result<BaseCRUDFormResponse> {
        return runCatching {
            service().deleteForm(formId)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getStatisticsForm(request: StatisticsRequest): Result<StatisticsResponse> {
        return runCatching {
            service().getStatisticsForm(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun countForms(): Result<CountFormsResponse> {
        return runCatching {
            service().countForms()
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun getListStudents(): Result<StudentResponse> {
        return runCatching {
            service().getListStudents()
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun sendOTPSignUp(request: OTPSignUpRequest): Result<OTPResponse> {
        return runCatching {
            service().sendOTPSignUp(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                return@mapCatching when (it.info?.status) {
                    0 -> it
                    1 -> throw Exception("Mã sinh viên đã tồn tại!")
                    2 -> throw Exception("Email đã tồn tại!")
                    else -> throw Exception(DEFAULT_ERROR_MESSAGE)
                }
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun checkOTP(request: OTPCheckRequest): Result<OTPResponse> {
        return runCatching {
            service().checkOTP(request)
        }.mapCatching {
            logd("checkOTP: $it")
            if (it.message == "Successfull") {
                return@mapCatching when (it.info?.status) {
                    0 -> it
                    1 -> throw Exception("OTP đã hết hạn, nhấn gửi lại!")
                    2 -> throw Exception("Sai mã OTP!")
                    3 -> throw Exception("Bạn nhập sai OTP quá nhiều. Vui lòng thử lại sau!")
                    else -> throw Exception(DEFAULT_ERROR_MESSAGE)
                }
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun sendOTPChangePass(request: OTPChangePassRequest): Result<OTPResponse> {
        return runCatching {
            service().sendOTPChangePass(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                return@mapCatching when (it.info?.status) {
                    0 -> it
                    else -> throw Exception(DEFAULT_ERROR_MESSAGE)
                }
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun updateLockStatus(request: LockStudentRequest): Result<LockStudentResponse> {
        return runCatching {
            service().updateLockStatus(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }

    override suspend fun checkLockStatus(request: CheckLockStudentRequest): Result<CheckLockStatusResponse> {
        return runCatching {
            service().checkLockStatus(request)
        }.mapCatching {
            if (it.message == "Successfull") {
                it
            } else {
                throw Exception(it.message ?: DEFAULT_ERROR_MESSAGE)
            }
        }
    }
}