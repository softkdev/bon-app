package com.example.chikoorder.data.sms

interface SmsSender {
    suspend fun sendSms(phone: String, message: String): Boolean
}