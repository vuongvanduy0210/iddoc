package com.duyvv.kmadoc.ui.otp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.base.BaseNonBindingFragment
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.OTPChangePassRequest
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import es.dmoral.toasty.Toasty

@AndroidEntryPoint
class OtpFragment : BaseNonBindingFragment<OtpViewModel>() {

    override val viewModel: OtpViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val flowTypeName = arguments?.getString("flow_type") ?: OtpFlowType.SIGN_UP.name
        val flowType = OtpFlowType.valueOf(flowTypeName)

        val dataJson = arguments?.getString("data_json")
        val gson = Gson()
        var email = ""
        if (dataJson != null) {
            when (flowType) {
                OtpFlowType.SIGN_UP -> {
                    val signUpRequest = gson.fromJson(dataJson, SignUpRequest::class.java)
                    email = signUpRequest.email ?: ""
                    viewModel.initSignUpData(signUpRequest)
                }

                OtpFlowType.RESET_PASSWORD -> {
                    val resetRequest = gson.fromJson(dataJson, OTPChangePassRequest::class.java)
                    email = resetRequest.email ?: ""
                    viewModel.initResetPasswordData(resetRequest)
                }
            }
        }

        return ComposeView(requireContext()).apply {
            setContent {
                OtpVerificationScreen(
                    viewModel = viewModel,
                    email = email,
                    onClickBack = {
                        findNavController().navigateUp()
                    },
                )
            }
        }
    }

    override fun handleEffect(effect: MviEffect) {
        when (effect) {
            is OTPEffect.SignUpSuccess -> {
                Toasty.success(requireContext(), "Đăng ký thành công!").show()
                findNavController().popBackStack(R.id.authFragment, false)
            }

            is OTPEffect.ChangePassSuccess -> {
                Toasty.success(requireContext(), "Đổi mật khẩu thành công!").show()
                findNavController().popBackStack(R.id.changePassFragment, true)
            }
        }
    }

    // Companion object để tiện gọi (Optional)
    companion object {
        const val KEY_EMAIL = "email"
        const val KEY_DATA_JSON = "data_json"
        const val KEY_FLOW_TYPE = "flow_type"
    }
}