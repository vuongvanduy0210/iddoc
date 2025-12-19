package com.duyvv.kmadoc.data.usecase

import com.duyvv.kmadoc.base.UseCase
import com.duyvv.kmadoc.data.dto.request.OTPSignUpRequest
import com.duyvv.kmadoc.data.dto.response.OTPResponse
import com.duyvv.kmadoc.data.repository.FormManagementRepository
import com.duyvv.kmadoc.util.flowFromSuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SendOTPSignUpUseCase @Inject constructor(
    private val repo: FormManagementRepository
) : UseCase<OTPSignUpRequest, Result<OTPResponse>> {
    override fun execute(value: OTPSignUpRequest?): Flow<Result<OTPResponse>> =
        flowFromSuspend {
            repo.sendOTPSignUp(value!!)
        }.flowOn(Dispatchers.IO)
}