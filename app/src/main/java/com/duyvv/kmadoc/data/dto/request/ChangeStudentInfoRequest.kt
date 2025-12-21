package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class ChangeStudentInfoRequest(
    @SerializedName("birthPlace")
    val birthPlace: String? = null,
    @SerializedName("class")
    val className: String? = null,
    @SerializedName("gender")
    val gender: Int? = null,
    @SerializedName("phoneNumber")
    val phoneNumber: String? = null,
    @SerializedName("studentCode")
    val studentCode: String? = null,
    @SerializedName("username")
    val username: String? = null
)