package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.SessionManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class RattilApiClient(private val sessionManager: SessionManager) {

  val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val dynamicBaseUrlInterceptor = Interceptor { chain ->
    val original = chain.request()
    val configuredBase = sessionManager.peekBaseUrl().toHttpUrlOrNull()
    if (configuredBase == null) {
      return@Interceptor chain.proceed(original)
    }

    val bootstrapHost = "localhost"
    val newUrl = if (original.url.host == bootstrapHost) {
      val basePath = configuredBase.encodedPath.trimEnd('/')
      val originalPath = original.url.encodedPath.removePrefix("/api/v1")
      val combinedPath = (basePath + originalPath).let { if (it.startsWith("/")) it else "/$it" }
      original.url.newBuilder()
        .scheme(configuredBase.scheme)
        .host(configuredBase.host)
        .port(configuredBase.port)
        .encodedPath(combinedPath)
        .build()
    } else {
      original.url
    }

    chain.proceed(original.newBuilder().url(newUrl).build())
  }

  private val authInterceptor = Interceptor { chain ->
    val requestBuilder = chain.request().newBuilder()
      .header("Accept", "application/json")
      .header("Content-Type", "application/json")

    val tokenUsed = sessionManager.peekToken()
    if (!tokenUsed.isNullOrBlank()) {
      requestBuilder.header("Authorization", "Bearer $tokenUsed")
    }

    val response = chain.proceed(requestBuilder.build())
    val pathSegments = chain.request().url.pathSegments
    val isLoginRequest = chain.request().method == "POST" && pathSegments.takeLast(2) == listOf("auth", "login")
    if (response.code == 401 && !isLoginRequest && !tokenUsed.isNullOrBlank()) {
      sessionManager.notifySessionExpired(tokenUsed)
    }
    response
  }

  private val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = if (BuildConfig.DEBUG) {
      HttpLoggingInterceptor.Level.BASIC
    } else {
      HttpLoggingInterceptor.Level.NONE
    }
  }

  private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .addInterceptor(dynamicBaseUrlInterceptor)
    .addInterceptor(authInterceptor)
    .addInterceptor(loggingInterceptor)
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(25, TimeUnit.SECONDS)
    .writeTimeout(25, TimeUnit.SECONDS)
    .build()

  private val retrofit: Retrofit = Retrofit.Builder()
    // Retrofit requires a syntactically valid URL. The interceptor replaces this local bootstrap
    // host whenever a user-configured API base URL exists; no test host is shipped by default.
    .baseUrl("https://localhost/api/v1/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

  val apiService: RattilApiService = retrofit.create(RattilApiService::class.java)
}
