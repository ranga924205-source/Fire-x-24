package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

/**
 * Guarantees FirebaseApp is initialized reliably across cold starts, OEM ROMs,
 * and split/exported APK launches using the google-services.json generated resources.
 *
 * Uses dynamic resource lookup (getIdentifier) instead of compile-time R.string.google_*
 * references so CI builds never fail with unresolved references when google-services.json
 * is supplied externally.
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

                // 2) Fallback: construct FirebaseOptions dynamically from generated resources.
                val appId = safeString(appContext, "google_app_id")
                val apiKey = safeString(appContext, "google_api_key")
                val projectId = safeString(appContext, "project_id")
                val senderId = safeString(appContext, "gcm_defaultSenderId")
                val storageBucket = safeString(appContext, "google_storage_bucket")

                if (appId.isBlank() || apiKey.isBlank() || projectId.isBlank()) {
                    val msg = "google-services.json missing in this APK build. Add app/google-services.json before building."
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

    private fun safeString(context: Context, name: String): String {
        return try {
            val resId = context.resources.getIdentifier(name, "string", context.packageName)
            if (resId != 0) context.getString(resId).trim() else ""
        } catch (_: Throwable) {
            ""
        }
    }
}
