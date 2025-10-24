package com.example.chikoorder.data.sms

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class RetrofitSmsSender(
    private val apiUrl: String,
    private val apiKey: String
) : SmsSender {
    override suspend fun sendSms(phone: String, message: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // Example: make a simple POST JSON payload
            val client = OkHttpClient()
            val json = "{ \"to\": \"$phone\", \"message\": \"${message.replace("\"", "\\\"")}\" }"
            val reqBody = json.toRequestBody("application/json".toMediaTypeOrNull())
            val request = Request.Builder()
                .url(apiUrl) // TODO: Replace with actual provider URL
                .addHeader("Authorization", "Bearer $apiKey") // TODO: adjust header as provider requires
                .post(reqBody)
                .build()
            val resp = client.newCall(request).execute()
            resp.use { r ->
                return@withContext r.isSuccessful
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }
}