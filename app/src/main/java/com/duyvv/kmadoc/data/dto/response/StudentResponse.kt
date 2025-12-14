package com.duyvv.kmadoc.data.dto.response


import com.google.gson.annotations.SerializedName

data class StudentResponse(
    @SerializedName("info")
    val info: List<StudentDTO>? = null,
    @SerializedName("message")
    val message: String? = null
)