package com.duyvv.kmadoc.ui.otp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.ui.component.BaseButton
import com.duyvv.kmadoc.ui.component.BaseHeaderView

@Composable
fun OtpVerificationScreen(
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel,
    email: String = "example@kmadoc.com", // Email truyền từ màn trước
    onClickBack: () -> Unit,
) {
    val otpCode = viewModel.otpCode.collectAsStateWithLifecycle().value
    val timer = viewModel.timer.collectAsStateWithLifecycle().value
    val isResendEnabled = viewModel.isResendEnabled.collectAsStateWithLifecycle().value

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        BaseHeaderView(
            modifier = modifier.align(Alignment.TopCenter),
            onClickBack = onClickBack,
            title = "Xác thực OTP"
        )

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Vui lòng nhập mã xác thực gồm 6 số đã được gửi tới địa chỉ email:",
                textAlign = TextAlign.Center,
                color = colorResource(R.color.textSecondary), // Hoặc Color.Gray
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = email,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Component nhập OTP (Xem code ở phần 3)
            OtpInputField(
                otpText = otpCode,
                onOtpTextChange = { viewModel.updateOtpCode(it) }
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Đếm ngược và Gửi lại
            Text(
                text = buildAnnotatedString {
                    append("Bạn chưa nhận được mã? ")
                    if (isResendEnabled) {
                        withStyle(
                            style = SpanStyle(
                                color = colorResource(R.color.primary_color),
                                fontWeight = FontWeight.Bold
                            )
                        ) { // Thay bằng màu chủ đạo
                            append("Gửi lại")
                        }
                    } else {
                        append("Gửi lại sau ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("${timer}s")
                        }
                    }
                },
                modifier = Modifier.clickable(enabled = isResendEnabled) {
                    viewModel.resendOtp(email)
                },
                fontSize = 14.sp,
                color = if (isResendEnabled) colorResource(R.color.primary_color) else Color.Gray
            )

            Spacer(modifier = Modifier.height(40.dp))

            BaseButton(
                modifier = modifier.height(65.dp),
                text = "Xác nhận",
                onClickButton = {
                    viewModel.verifyOtp(email)
                },
                enabled = otpCode.length == 6
            )
        }
    }
}