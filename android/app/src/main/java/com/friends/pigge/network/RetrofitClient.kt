package com.friends.pigge.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Real-device testing: point at the dev machine's LAN IP (same Wi-Fi as the phone).
    // pigge_server does not override server.port, so it runs on Spring Boot's default 8080.
    private const val BASE_URL = "http://192.168.45.144:8080/"

    val api: AppApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AppApi::class.java)
    }
}

