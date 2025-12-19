package com.duyvv.kmadoc.data.usecase

import com.duyvv.kmadoc.base.UseCase
import com.duyvv.kmadoc.data.dto.request.OTPChangePassRequest
import com.duyvv.kmadoc.data.dto.response.OTPResponse
import com.duyvv.kmadoc.data.repository.FormManagementRepository
import com.duyvv.kmadoc.util.flowFromSuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SendOTPChangePassUseCase @Inject constructor(
    private val repo: FormManagementRepository
) : UseCase<OTPChangePassRequest, Result<OTPResponse>> {
    override fun execute(value: OTPChangePassRequest?): Flow<Result<OTPResponse>> =
        flowFromSuspend {
            repo.sendOTPChangePass(value!!)
        }.flowOn(Dispatchers.IO)
}