package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class OTPSignUpRequest(
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("formBody")
    val signUpRequest: SignUpRequest? = null,
    @SerializedName("type")
    val type: Int? = null
)

data class SignUpRequest(
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("gender")
    val gender: Int? = null,
    @SerializedName("password")
    val password: String? = null,
    @SerializedName("studentCode")
    val studentCode: String? = null,
    @SerializedName("username")
    val username: String? = null,
)