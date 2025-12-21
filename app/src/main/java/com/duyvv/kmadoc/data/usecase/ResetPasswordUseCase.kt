package com.duyvv.kmadoc.data.usecase

import com.duyvv.kmadoc.base.UseCase
import com.duyvv.kmadoc.data.dto.request.ChangePassRequest
import com.duyvv.kmadoc.data.dto.response.SignUpResponse
import com.duyvv.kmadoc.data.repository.AuthRepository
import com.duyvv.kmadoc.data.repository.FormManagementRepository
import com.duyvv.kmadoc.util.flowFromSuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

data class ChangePasswordParams(
    val request: ChangePassRequest,
    val otpToken: String
)

class ChangePasswordUseCase @Inject constructor(
    private val repo: FormManagementRepository
) : UseCase<ChangePasswordParams, Result<SignUpResponse>> {
    override fun execute(value: ChangePasswordParams?): Flow<Result<SignUpResponse>> =
        flowFromSuspend {
            repo.changePass(value!!)
        }.flowOn(Dispatchers.IO)
}