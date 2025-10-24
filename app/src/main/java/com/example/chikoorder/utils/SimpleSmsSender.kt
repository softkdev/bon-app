package com.example.chikoorder.utils

import android.app.Application
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast

object SimpleSmsSender {

    private lateinit var applicationContext: Application
    private const val PREFS_NAME = "simple_sms_settings"
    private const val KEY_SMS_ENABLED = "sms_enabled"

    fun initialize(context: Application) {
        applicationContext = context
    }

    fun sendSms(phoneNumber: String, message: String) {
        try {
            android.util.Log.d("SimpleSmsSender", "=== SMS Sending Process Started ===")
            android.util.Log.d("SimpleSmsSender", "Recipient: $phoneNumber")
            android.util.Log.d("SimpleSmsSender", "Message: $message")
            android.util.Log.d("SimpleSmsSender", "Message length: ${message.length} characters")

            // Check if SMS is enabled
            android.util.Log.d("SimpleSmsSender", "Checking if SMS is enabled...")
            if (!isSmsEnabled()) {
                android.util.Log.w("SimpleSmsSender", "SMS is disabled in settings")
                Toast.makeText(
                                applicationContext,
                                "پیامک در تنظیمات غیرفعال است",
                                Toast.LENGTH_SHORT
                        )
                        .show()
                return
            }
            android.util.Log.d("SimpleSmsSender", "SMS is enabled ✅")

            // Get SmsManager
            android.util.Log.d("SimpleSmsSender", "Getting SmsManager...")
            val smsManager: SmsManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6.0 (API 23) and above
                android.util.Log.d(
                        "SimpleSmsSender",
                        "Using modern SmsManager (API ${Build.VERSION.SDK_INT})"
                )
                smsManager = applicationContext.getSystemService(SmsManager::class.java)
            } else {
                android.util.Log.d(
                        "SimpleSmsSender",
                        "Using legacy SmsManager (API ${Build.VERSION.SDK_INT})"
                )
                @Suppress("DEPRECATION") smsManager = SmsManager.getDefault()
            }
            android.util.Log.d("SimpleSmsSender", "SmsManager obtained successfully")

            // Send SMS
            android.util.Log.d("SimpleSmsSender", "Calling sendTextMessage...")
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            android.util.Log.d("SimpleSmsSender", "sendTextMessage called successfully ✅")

            // Show success message
            Toast.makeText(applicationContext, "پیامک ارسال شد ✅", Toast.LENGTH_SHORT).show()
            android.util.Log.d("SimpleSmsSender", "SMS sending process completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("SimpleSmsSender", "SMS sending failed: ${e.message}", e)
            android.util.Log.e("SimpleSmsSender", "Exception type: ${e.javaClass.simpleName}")
            android.util.Log.e("SimpleSmsSender", "Stack trace:", e)

            // Handle potential errors, e.g., show an error Toast
            Toast.makeText(
                            applicationContext,
                            "خطا در ارسال پیامک: ${e.message}",
                            Toast.LENGTH_LONG
                    )
                    .show()
            e.printStackTrace()
        }
    }

    // Simple settings management
    fun isSmsEnabled(): Boolean {
        val prefs =
                applicationContext.getSharedPreferences(
                        PREFS_NAME,
                        android.content.Context.MODE_PRIVATE
                )
        val isEnabled = prefs.getBoolean(KEY_SMS_ENABLED, true) // Default to enabled
        android.util.Log.d("SimpleSmsSender", "SMS enabled status: $isEnabled")
        return isEnabled
    }

    fun setSmsEnabled(enabled: Boolean) {
        android.util.Log.d("SimpleSmsSender", "Setting SMS enabled to: $enabled")
        val prefs =
                applicationContext.getSharedPreferences(
                        PREFS_NAME,
                        android.content.Context.MODE_PRIVATE
                )
        prefs.edit().putBoolean(KEY_SMS_ENABLED, enabled).apply()
        android.util.Log.d("SimpleSmsSender", "SMS enabled setting saved successfully")
    }
}
