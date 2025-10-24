package com.example.chikoorder.data.sms

import android.content.Context
import android.telephony.SmsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SmsManagerSender(private val context: Context) : SmsSender {
    override suspend fun sendSms(phone: String, message: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            @Suppress("DEPRECATION")
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(phone, null, message, null, null)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}