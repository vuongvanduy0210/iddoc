package com.duyvv.kmadoc.di

import android.util.Log
import com.duyvv.kmadoc.data.remote.service.FormManagementService
import com.duyvv.kmadoc.data.remote.service.OCRService
import com.duyvv.kmadoc.util.AuthEventManager
import com.duyvv.kmadoc.util.SharePreferenceExt
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import okhttp3.Interceptor
import java.security.SecureRandom
import java.security.cert.X509Certificate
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
    @FormManagementClient
    fun provideFormManagementHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                config {
                    addInterceptor(Interceptor { chain ->
                        val request = chain.request()
                        val response = chain.proceed(request)

                        // Kiểm tra mã lỗi 423
                        if (response.code == 423) {
                            Log.d("TAG", "OkHttp Interceptor: Bắt được 423 Locked")

                            try {
                                // Sử dụng peekBody để đọc nội dung mà không làm hỏng luồng dữ liệu (không consume response)
                                // Đọc tối đa 1MB text để check message
                                val errorBody = response.peekBody(1024 * 1024).string()

                                Log.d("TAG", "Error Body: $errorBody")

                                if (errorBody.contains("Account is locked! please contact admin to unlock.")) {
                                    Log.d("TAG", "Triggering Logout...")

                                    // Thực hiện logout
                                    AuthEventManager.triggerLogout()
                                }
                            } catch (e: Exception) {
                                Log.e("TAG", "Lỗi đọc body trong Interceptor: ${e.message}")
                                e.printStackTrace()
                            }
                        }
                        response
                    })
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

            defaultRequest {
                url("https://${SharePreferenceExt.lastDomain}:3443/")
                header("Authorization", "Bearer ${SharePreferenceExt.token}")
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
    fun provideFormManagementService(@FormManagementClient client: HttpClient): FormManagementService {
        return FormManagementService(client)
    }

    @Provides
    @Singleton
    fun provideOCRService(@OCRClient client: HttpClient): OCRService {
        return OCRService(client)
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FormManagementClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OCRClient