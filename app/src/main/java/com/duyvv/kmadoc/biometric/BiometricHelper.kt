package com.duyvv.kmadoc.biometric

import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class BiometricHelper(private val fragment: Fragment) {

    private val context = fragment.requireContext()
    private val executor = ContextCompat.getMainExecutor(context)

    fun authenticate(onSuccess: () -> Unit) {
        val biometricPrompt = BiometricPrompt(
            fragment,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(context, "Xác thực thành công!", Toast.LENGTH_SHORT).show()
                    onSuccess.invoke()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Bỏ qua lỗi khi người dùng bấm Hủy hoặc Back
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                        Toast.makeText(context, "Lỗi xác thực: $errString", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(context, "Xác thực thất bại, vui lòng thử lại!", Toast.LENGTH_SHORT).show()
                }
            }
        )

        // 2. Cấu hình Prompt (Giữ nguyên setNegativeButtonText như cũ)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Xác thực sinh trắc học")
            .setSubtitle("Vui lòng xác thực vân tay hoặc khuôn mặt để tạo đơn")
            .setNegativeButtonText("Hủy")
            .build()

        // 3. Gọi xác thực
        biometricPrompt.authenticate(promptInfo)
    }
}