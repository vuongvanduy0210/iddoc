package com.duyvv.kmadoc.data.dto.response


import com.google.gson.annotations.SerializedName

data class StudentInfoResponse(
    @SerializedName("info")
    val info: StudentDTO? = null,
    @SerializedName("message")
    val message: String? = null
)