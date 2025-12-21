package com.duyvv.kmadoc.data.usecase

import com.duyvv.kmadoc.base.UseCase
import com.duyvv.kmadoc.data.dto.request.LockStudentRequest
import com.duyvv.kmadoc.data.dto.response.LockStudentResponse
import com.duyvv.kmadoc.data.repository.FormManagementRepository
import com.duyvv.kmadoc.util.flowFromSuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class UpdateLockStatusUseCase @Inject constructor(
    private val repository: FormManagementRepository
) : UseCase<LockStudentRequest, Result<LockStudentResponse>> {

    override fun execute(value: LockStudentRequest?): Flow<Result<LockStudentResponse>> =
        flowFromSuspend {
            repository.updateLockStatus(value!!)
        }.flowOn(Dispatchers.IO)
}