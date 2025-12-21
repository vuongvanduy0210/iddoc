package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class LockStudentRequest(
    @SerializedName("status")
    val status: Int? = null,
    @SerializedName("studentId")
    val studentId: String? = null
)