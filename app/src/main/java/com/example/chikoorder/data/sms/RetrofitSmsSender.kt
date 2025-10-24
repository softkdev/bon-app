package com.example.chikoorder.data.sms

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RetrofitSmsSender(private val apiUrl: String, private val apiKey: String) : SmsSender {
    override suspend fun sendSms(phone: String, message: String): Boolean =
            withContext(Dispatchers.IO) {
                try {
                    // برای تست، همیشه true برمی‌گردانیم
                    // در پروژه واقعی باید API واقعی استفاده شود
                    android.util.Log.d("SMS", "Sending SMS to $phone: $message")
                    return@withContext true

                    // کد واقعی برای ارسال SMS (فعلاً غیرفعال)
                    /*
                    val client = OkHttpClient()
                    val json = "{ \"to\": \"$phone\", \"message\": \"${message.replace("\"", "\\\"")}\" }"
                    val reqBody = json.toRequestBody("application/json".toMediaTypeOrNull())
                    val request = Request.Builder()
                        .url(apiUrl)
                        .addHeader("Authorization", "Bearer $apiKey")
                        .post(reqBody)
                        .build()
                    val resp = client.newCall(request).execute()
                    resp.use { r ->
                        return@withContext r.isSuccessful
                    }
                    */
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext false
                }
            }
}
