package com.duyvv.kmadoc.data.dto.response


import com.google.gson.annotations.SerializedName

data class CheckLockStatusResponse(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("status")
    val status: Int? = null
)