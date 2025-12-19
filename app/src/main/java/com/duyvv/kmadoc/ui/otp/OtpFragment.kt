package com.duyvv.kmadoc.ui.otp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.base.BaseNonBindingFragment
import com.duyvv.kmadoc.base.mvi.MviEffect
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
        val email = arguments?.getString("email") ?: ""
        val signUpDataJson = arguments?.getString("sign_up_data")
        if (signUpDataJson != null) {
            val signUpRequest = Gson().fromJson(signUpDataJson, SignUpRequest::class.java)
            viewModel.setSignUpData(signUpRequest)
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
                Toasty.success(requireContext(), "Đăng ký thành công").show()
                findNavController().popBackStack(R.id.authFragment, false)
            }
        }
    }
}