package com.friends.pigge.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 is the Android emulator's alias for the host machine's localhost.
    // pigge_server does not override server.port, so it runs on Spring Boot's default 8080.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: AppApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AppApi::class.java)
    }
}

