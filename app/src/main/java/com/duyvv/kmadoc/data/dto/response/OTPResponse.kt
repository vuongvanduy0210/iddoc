package com.duyvv.kmadoc.data.dto.response


import com.google.gson.annotations.SerializedName

data class OTPResponse(
    @SerializedName("info")
    val info: OTPInfo? = null,
    @SerializedName("message")
    val message: String? = null
)

data class OTPInfo(
    @SerializedName("status")
    val status: Int? = null,
    @SerializedName("otpAuthToken")
    val otpAuthToken: String? = null,
)