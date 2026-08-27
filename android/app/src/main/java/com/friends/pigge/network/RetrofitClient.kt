package com.friends.pigge.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 is the Android emulator's alias for the host machine's localhost.
    // pigge_server does not override server.port, so it runs on Spring Boot's default 8080.
    private const val BASE_URL = "http://192.168.45.144:8080/"

    // AI 답변(Ollama)은 응답까지 수십 초가 걸릴 수 있어 기본 10초 타임아웃보다 넉넉하게 잡는다.
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    val api: AppApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AppApi::class.java)
    }
}
