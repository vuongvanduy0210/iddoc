package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class OTPCheckRequest(
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("otp")
    val otp: String? = null,
    @SerializedName("type")
    val type: Int? = null
)