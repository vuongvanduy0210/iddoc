package com.duyvv.kmadoc.di

import com.duyvv.kmadoc.util.SharePreferenceExt

class TokenProvider {
    fun getAccessToken(): String = SharePreferenceExt.token
    fun getRefreshToken(): String = SharePreferenceExt.refreshToken

    fun save(access: String, refresh: String) {
        SharePreferenceExt.token = access
        SharePreferenceExt.refreshToken = refresh
    }

    fun clear() {
        SharePreferenceExt.token = ""
        SharePreferenceExt.refreshToken = ""
    }
}
