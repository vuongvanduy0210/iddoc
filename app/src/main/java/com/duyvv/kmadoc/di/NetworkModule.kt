package com.duyvv.kmadoc.di

import android.util.Log
import com.duyvv.kmadoc.data.dto.response.LoginResponse
import com.duyvv.kmadoc.data.remote.service.FormManagementService
import com.duyvv.kmadoc.data.remote.service.OCRService
import com.duyvv.kmadoc.util.AuthEventManager
import com.duyvv.kmadoc.util.SharePreferenceExt
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import okhttp3.Interceptor
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.inject.Provider
import javax.inject.Qualifier
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Singleton
    @Provides
    fun provideTokenProvider(): TokenProvider {
        return TokenProvider()
    }

    @Singleton
    @Provides
    @UnAuthClient
    fun provideUnAuthHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                config {
                    val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                        override fun checkClientTrusted(
                            chain: Array<out X509Certificate>?,
                            authType: String?
                        ) {
                        }

                        override fun checkServerTrusted(
                            chain: Array<out X509Certificate>?,
                            authType: String?
                        ) {
                        }

                        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                    })
                    val sslContext = SSLContext.getInstance("SSL")
                    sslContext.init(null, trustAllCerts, SecureRandom())
                    sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                    hostnameVerifier { _, _ -> true }
                }
            }
            install(ContentNegotiation) { gson() }
            install(Logging) { level = LogLevel.ALL }

            defaultRequest {
                url("https://${SharePreferenceExt.lastDomain}:3443/")
                contentType(ContentType.Application.Json)
            }
        }
    }


    @Provides
    @AuthClient
    fun provideFormManagementHttpClient(tokenProvider: TokenProvider): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                config {
                    // ... (Giữ nguyên phần Interceptor bắt lỗi 423 và SSL Config của bạn)
                    addInterceptor(Interceptor { chain ->
                        val request = chain.request()
                        val response = chain.proceed(request)
                        if (response.code == 423) {
                            // ... Logic logout giữ nguyên
                            try {
                                val errorBody = response.peekBody(1024 * 1024).string()
                                if (errorBody.contains("Account is locked! please contact admin to unlock.")) {
                                    AuthEventManager.triggerLogout()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        response
                    })
                    // ... SSL Config giữ nguyên
                    val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                        override fun checkClientTrusted(
                            chain: Array<out X509Certificate>?,
                            authType: String?
                        ) {
                        }

                        override fun checkServerTrusted(
                            chain: Array<out X509Certificate>?,
                            authType: String?
                        ) {
                        }

                        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                    })
                    val sslContext = SSLContext.getInstance("SSL")
                    sslContext.init(null, trustAllCerts, SecureRandom())
                    sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                    hostnameVerifier { _, _ -> true }
                }
            }

            install(ContentNegotiation) {
                gson()
            }

            install(Logging) {
                level = LogLevel.ALL
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val access = tokenProvider.getAccessToken()
                        val refresh = tokenProvider.getRefreshToken()
                        Log.d(
                            "TAG++++++++++++++",
                            "provideFormManagementHttpClient: $access, $refresh"
                        )
                        if (access.isNotBlank()) {
                            BearerTokens(access, refresh)
                        } else {
                            null
                        }
                    }
                    refreshTokens {
                        try {
                            val refreshToken = oldTokens?.refreshToken ?: return@refreshTokens null
                            val path = if (SharePreferenceExt.isAdminAccount) "admins" else "students"
                            val response =
                                client.post("https://${SharePreferenceExt.lastDomain}:3443/v1/$path/refresh") {
                                    setBody(mapOf("refreshToken" to refreshToken))
                                    markAsRefreshTokenRequest() // Đánh dấu đây là request refresh để tránh loop
                                }
                                    .body<LoginResponse>() // Đảm bảo LoginResponse match với response trả về
                            Log.d("TAG+++", "provideFormManagementHttpClient: $response")
                            val newAccess = response.info?.accessToken ?: ""
                            val newRefresh = response.info?.refreshToken ?: ""
                            if (newAccess.isNotBlank()) {
                                tokenProvider.save(newAccess, newRefresh.ifBlank { refreshToken })
                                BearerTokens(newAccess, newRefresh.ifBlank { refreshToken })
                            } else {
                                null
                            }
                        } catch (e: Exception) {
                            Log.e("TAG+++", "provideFormManagementHttpClient: ${e.message}")
                            tokenProvider.clear()
                            null
                        }
                    }
                }
            }

            defaultRequest {
                url("https://${SharePreferenceExt.lastDomain}:3443/")
                contentType(ContentType.Application.Json)
            }
        }
    }


    @Singleton
    @Provides
    @OCRClient
    fun provideOCRHttpClient(): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                gson()
            }

            install(Logging) {
                level = LogLevel.ALL
                logger = object : Logger {
                    override fun log(message: String) {
                        println("HTTP Client: $message")
                    }

                }
            }

            install(HttpRedirect)

            defaultRequest {
                url("http://${SharePreferenceExt.lastDomain}:8000/")
                contentType(ContentType.Application.Json)
            }
        }
    }

    @Provides
    @Singleton
    fun provideFormManagementService(
        @AuthClient clientProvider: Provider<HttpClient>
    ): FormManagementService {
        return FormManagementService(clientProvider)
    }

    @Provides
    @Singleton
    fun provideOCRService(@OCRClient client: HttpClient): OCRService {
        return OCRService(client)
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UnAuthClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OCRClient