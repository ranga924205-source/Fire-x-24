package com.example

import android.app.Application
import com.example.data.FirebaseInitHelper
import com.example.notifications.FireX24MessagingService

class FireX24Application : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseInitHelper.ensureInitialized(this)
        FireX24MessagingService.ensureChannel(this)
    }
}
