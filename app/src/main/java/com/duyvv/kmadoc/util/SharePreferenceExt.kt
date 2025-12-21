package com.duyvv.kmadoc.util

import android.content.Context
import android.content.SharedPreferences
import com.duyvv.kmadoc.data.model.UserInfo
import com.google.gson.Gson

object SharePreferenceExt {
    var username: String
        get() = SharePreferences.valueOf("user_name", "")
        set(value) {
            SharePreferences.setValue("user_name", value)
        }

    @JvmStatic
    var password
        get(): String {
            return SharePreferences.valueOf("password", "")
        }
        set(value) {
            SharePreferences.setValue("password", value)
        }

    var token
        get(): String {
            return SharePreferences.valueOf("token", "")
        }
        set(value) {
            SharePreferences.setValue("token", value)
        }

    var refreshToken
        get(): String {
            return SharePreferences.valueOf("refresh_token", "")
        }
        set(value) {
            SharePreferences.setValue("refresh_token", value)
        }

    var userInfo
        get(): UserInfo {
            return try {
                token.toUserInfo()
            } catch (e: Exception) {
                UserInfo() // Trả về object rỗng nếu parse lỗi
            }
        }
        set(value) {

        }

    var lastDomain
        get(): String {
            return SharePreferences.valueOf("last_domain", "192.168.0.1")
        }
        set(value) {
            SharePreferences.setValue("last_domain", value)
        }

    val isAdminAccount
        get() = userInfo.role == "ADMIN"

    object SharePreferences {

        private const val NAME = "prox_share_preference"
        private const val MODE = Context.MODE_PRIVATE
        lateinit var preferences: SharedPreferences
            private set

        var initialed: Boolean = false

        @JvmStatic
        fun init(context: Context) {
            preferences = context.getSharedPreferences(NAME, MODE)
            initialed = true
        }

        inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
            val editor = edit()
            operation(editor)
            editor.apply()
        }

        inline fun <reified T> valueOf(key: String, defaultValue: T): T {
            return try {
                if (!initialed) return defaultValue

                when (defaultValue) {
                    is Boolean -> {
                        preferences.getBoolean(key, defaultValue) as T
                    }

                    is Int -> {
                        preferences.getInt(key, defaultValue) as T
                    }

                    is Float -> {
                        preferences.getFloat(key, defaultValue) as T
                    }

                    is Long -> {
                        preferences.getLong(key, defaultValue) as T
                    }

                    is String -> {
                        preferences.getString(key, defaultValue) as T
                    }

                    else -> {
                        val json = preferences.getString(key, "")
                        if (json.isNullOrBlank()) return defaultValue
                        try {
                            Gson().fromJson(json, T::class.java) ?: defaultValue
                        } catch (e: Exception) {
                            defaultValue
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                defaultValue
            }
        }

        inline fun <reified T> setValue(key: String, value: T) {
            try {
                if (!initialed) return

                when (value) {
                    is Boolean -> {
                        preferences.edit {
                            it.putBoolean(key, value)
                        }
                    }

                    is Int -> {
                        preferences.edit {
                            it.putInt(key, value)
                        }
                    }

                    is Float -> {
                        preferences.edit {
                            it.putFloat(key, value)
                        }
                    }

                    is Long -> {
                        preferences.edit {
                            it.putLong(key, value)
                        }
                    }

                    is String -> {
                        preferences.edit {
                            it.putString(key, value)
                        }
                    }

                    else -> {
                        preferences.edit {
                            it.putString(key, Gson().toJson(value))
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}