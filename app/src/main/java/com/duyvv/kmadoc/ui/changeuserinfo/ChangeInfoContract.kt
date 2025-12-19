package com.duyvv.kmadoc.ui.changeuserinfo

import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.OTPChangePassRequest

class ChangeInfoContract {
    sealed class ChangeInfoEffect : MviEffect {
        data object ChangeInfoSuccess : ChangeInfoEffect()
        data object GetStudentInfoSuccess : ChangeInfoEffect()
        data object GetAdminInfoSuccess : ChangeInfoEffect()

        data class SendOTPChangePassSuccess(val request: OTPChangePassRequest) : ChangeInfoEffect()
    }
}