package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class OTPChangePassRequest(
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("formBody")
    val changePassRequest: ChangePassRequest? = null,
    @SerializedName("type")
    val type: Int? = null
)

data class ChangePassRequest(
    @SerializedName("studentId")
    val studentId: String = "",
    @SerializedName("lastPassword")
    val lastPassword: String = "",
    @SerializedName("password")
    val password: String = "",
    @SerializedName("retypePassword")
    val retypePassword: String = ""
)