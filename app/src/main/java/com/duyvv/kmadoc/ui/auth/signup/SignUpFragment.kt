package com.duyvv.kmadoc.ui.auth.signup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.base.BaseNonBindingFragment
import com.duyvv.kmadoc.base.mvi.MviEffect
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.duyvv.kmadoc.ui.otp.OtpFlowType
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import es.dmoral.toasty.Toasty

@AndroidEntryPoint
class SignUpFragment : BaseNonBindingFragment<SignUpViewModel>() {
    override val viewModel: SignUpViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                SignUpScreen(
                    viewModel = viewModel,
                    onClickSignUp = {
                        viewModel.signUp()
                    },
                    onClickConfigDomain = {
                        navigate(R.id.fragmentConfigDomain)
                    },
                    onClickBack = {
                        findNavController().navigateUp()
                    },
                )
            }
        }
    }

    override fun handleEffect(effect: MviEffect) {
        when (effect) {
            is SignUpEffect.NavigateToOtp -> {
                val signUpRequest = SignUpRequest(
                    email = viewModel.email.value.trim(),
                    gender = if (viewModel.gender.value == "Nam") 1 else 0,
                    password = viewModel.password.value.trim(),
                    studentCode = viewModel.studentCode.value.trim(),
                    username = viewModel.userName.value.trim(),
                )
                navigateToOtpScreen(signUpRequest)
            }
        }
    }

    private fun navigateToOtpScreen(signUpRequest: SignUpRequest) {
        val gson = Gson()
        val bundle = Bundle().apply {
            putString("data_json", gson.toJson(signUpRequest))
            putString("flow_type", OtpFlowType.SIGN_UP.name)
        }
        try {
            findNavController().navigate(R.id.otpFragment, bundle)
        } catch (e: Exception) {
            Toasty.error(requireContext(), "Lỗi chuyển màn hình: ${e.message}").show()
            e.printStackTrace()
        }
    }

    override fun addObserver() {
        super.addObserver()

    }
}