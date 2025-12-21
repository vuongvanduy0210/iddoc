package com.duyvv.kmadoc.data.remote.service

import com.duyvv.kmadoc.data.dto.request.AdminLoginRequest
import com.duyvv.kmadoc.data.dto.request.SignUpRequest
import com.duyvv.kmadoc.data.dto.request.StudentLoginRequest
import com.duyvv.kmadoc.data.dto.response.LoginResponse
import com.duyvv.kmadoc.data.dto.response.SignUpResponse
import com.duyvv.kmadoc.di.UnAuthClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

class AuthService @Inject constructor(
    @param:UnAuthClient private val client: HttpClient
) {
    suspend fun adminLogin(request: AdminLoginRequest): LoginResponse {
        return client.post("v1/admins/login") {
            setBody(request)
        }.body()
    }

    suspend fun studentSignup(request: SignUpRequest, token: String): SignUpResponse {
        return client.post("v1/students/signup") {
            header("otp-authorization", "Bearer $token")
            setBody(request)
        }.body()
    }

    suspend fun studentLogin(request: StudentLoginRequest): LoginResponse {
        return client.post("v1/students/login") {
            setBody(request)
        }.body()
    }
}