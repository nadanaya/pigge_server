package com.friends.pigge

import android.app.Application
import android.util.Log

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Log.d(
            "API_KEY_TEST",
            "KEY=${BuildConfig.OPENAI_API_KEY}"
        )
    }
}
