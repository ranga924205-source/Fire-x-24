package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

/**
 * Guarantees FirebaseApp is initialized reliably across cold starts, OEM ROMs,
 * and split/exported APK launches using the google-services.json generated resources.
 */
object FirebaseInitHelper {
    private const val TAG = "FireX24Firebase"
    private val lock = Any()

    @Volatile
    var lastInitError: String? = null
        private set

    fun ensureInitialized(context: Context): FirebaseApp? {
        val appContext = context.applicationContext
        synchronized(lock) {
            return try {
                val existing = FirebaseApp.getApps(appContext)
                if (existing.isNotEmpty()) {
                    lastInitError = null
                    return existing.first()
                }

                // 1) Try standard google-services.json automatic initialization.
                val autoInit = try {
                    FirebaseApp.initializeApp(appContext)
                } catch (_: Throwable) {
                    null
                }
                if (autoInit != null) {
                    lastInitError = null
                    return autoInit
                }

                // 2) Fallback: construct FirebaseOptions explicitly from generated resources.
                val appId = appContext.getString(R.string.google_app_id).trim()
                val apiKey = appContext.getString(R.string.google_api_key).trim()
                val projectId = appContext.getString(R.string.project_id).trim()
                val senderId = runCatching {
                    appContext.getString(R.string.gcm_defaultSenderId).trim()
                }.getOrDefault("")
                val storageBucket = runCatching {
                    appContext.getString(R.string.google_storage_bucket).trim()
                }.getOrDefault("")

                if (appId.isBlank() || apiKey.isBlank() || projectId.isBlank()) {
                    val msg = "Firebase config missing from app resources."
                    lastInitError = msg
                    Log.e(TAG, msg)
                    return null
                }

                val builder = FirebaseOptions.Builder()
                    .setApplicationId(appId)
                    .setApiKey(apiKey)
                    .setProjectId(projectId)
                if (senderId.isNotBlank()) builder.setGcmSenderId(senderId)
                if (storageBucket.isNotBlank()) builder.setStorageBucket(storageBucket)

                val fallbackApp = FirebaseApp.initializeApp(appContext, builder.build())
                lastInitError = null
                Log.i(TAG, "Firebase initialized via explicit resource options for project=$projectId")
                fallbackApp
            } catch (t: Throwable) {
                val msg = t.message?.takeIf { it.isNotBlank() } ?: t::class.java.simpleName
                lastInitError = msg
                Log.e(TAG, "Firebase initialization failed: $msg", t)
                null
            }
        }
    }
}
