package com.duyvv.kmadoc.data.usecase

import com.duyvv.kmadoc.base.UseCase
import com.duyvv.kmadoc.data.dto.request.CheckLockStudentRequest
import com.duyvv.kmadoc.data.dto.response.CheckLockStatusResponse
import com.duyvv.kmadoc.data.repository.FormManagementRepository
import com.duyvv.kmadoc.util.flowFromSuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CheckLockStatusUseCase @Inject constructor(
    private val repository: FormManagementRepository
) : UseCase<CheckLockStudentRequest, Result<CheckLockStatusResponse>> {

    override fun execute(value: CheckLockStudentRequest?): Flow<Result<CheckLockStatusResponse>> =
        flowFromSuspend {
            repository.checkLockStatus(value!!)
        }.flowOn(Dispatchers.IO)
}