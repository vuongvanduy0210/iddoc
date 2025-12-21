package com.duyvv.kmadoc.data.dto.request


import com.google.gson.annotations.SerializedName

data class CheckLockStudentRequest(
    @SerializedName("studentId")
    val studentId: String? = null
)