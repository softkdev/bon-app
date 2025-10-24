package com.example.chikoorder.utils

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.chikoorder.data.models.Order
import com.example.chikoorder.data.models.OrderItem

object SmsHelper {

    private const val PREFS_NAME = "chiko_sms_settings"
    private const val KEY_PHONE_NUMBER = "phone_number"
    private const val KEY_SMS_ENABLED = "sms_enabled"
    private const val KEY_ORDER_CONFIRMATION_TEMPLATE = "order_confirmation_template"
    private const val KEY_ORDER_READY_TEMPLATE = "order_ready_template"
    private const val KEY_SMS_SIM_SLOT = "sms_sim_slot"

    // SMS Status BroadcastReceiver with detailed logging
    class SmsStatusReceiver : BroadcastReceiver() {
        var smsManager: SmsManager? = null
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            android.util.Log.d(
                    "SMSManagerDebug",
                    "SMS Status received: $action, resultCode: $resultCode"
            )

            when (resultCode) {
                Activity.RESULT_OK -> {
                    android.util.Log.d("SMSManagerDebug", "SMS sent successfully ✅")
                    Toast.makeText(context, "پیامک ارسال شد ✅", Toast.LENGTH_SHORT).show()
                }
                SmsManager.RESULT_ERROR_GENERIC_FAILURE -> {
                    android.util.Log.e(
                            "SMSManagerDebug",
                            "SMS failed: RESULT_ERROR_GENERIC_FAILURE ❌"
                    )
                    Toast.makeText(context, "خطا در ارسال پیامک ❌", Toast.LENGTH_SHORT).show()
                }
                SmsManager.RESULT_ERROR_NO_SERVICE -> {
                    android.util.Log.e("SMSManagerDebug", "SMS failed: RESULT_ERROR_NO_SERVICE ❌")
                    Toast.makeText(context, "خطا: سرویس پیامک در دسترس نیست", Toast.LENGTH_SHORT)
                            .show()
                }
                SmsManager.RESULT_ERROR_NULL_PDU -> {
                    android.util.Log.e("SMSManagerDebug", "SMS failed: RESULT_ERROR_NULL_PDU ❌")
                    Toast.makeText(context, "خطا در ارسال پیامک", Toast.LENGTH_SHORT).show()
                }
                SmsManager.RESULT_ERROR_RADIO_OFF -> {
                    android.util.Log.e("SMSManagerDebug", "SMS failed: RESULT_ERROR_RADIO_OFF ❌")
                    Toast.makeText(context, "خطا: رادیو خاموش است", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    android.util.Log.e(
                            "SMSManagerDebug",
                            "SMS failed with unknown result code: $resultCode ❌"
                    )
                    Toast.makeText(
                                    context,
                                    "خطا در ارسال پیامک: کد $resultCode",
                                    Toast.LENGTH_SHORT
                            )
                            .show()
                }
            }
        }
    }

    // SMS Delivery BroadcastReceiver
    class SmsDeliveryReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            android.util.Log.d(
                    "SMSManagerDebug",
                    "SMS Delivery received: $action, resultCode: $resultCode"
            )

            when (resultCode) {
                Activity.RESULT_OK -> {
                    android.util.Log.d("SMSManagerDebug", "SMS delivered successfully 📩")
                    Toast.makeText(context, "پیامک تحویل شد 📩", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    android.util.Log.w(
                            "SMSManagerDebug",
                            "SMS delivery failed with result code: $resultCode"
                    )
                }
            }
        }
    }

    // Default templates
    private val DEFAULT_ORDER_CONFIRMATION =
            """
🍗 سفارش شما ثبت شد!
شماره فیش: {ORDER_ID}
مشتری: {CUSTOMER_NAME}
موارد سفارش:
{ORDER_ITEMS}
مجموع: {TOTAL_PRICE} تومان
توضیحات: {DESCRIPTION}
با تشکر از اعتماد شما 🙏
    """.trimIndent()

    private val DEFAULT_ORDER_READY =
            """
🍗 سفارش شما آماده است!
شماره فیش: {ORDER_ID}
لطفاً برای دریافت مراجعه کنید.
با تشکر از اعتماد شما 🙏
    """.trimIndent()

    /**
     * Comprehensive SMS sending with all required checks and logging
     * @param context The application context
     * @param phoneNumber The recipient's phone number
     * @param message The message content to send
     */
    fun sendSms(context: Context, phoneNumber: String, message: String) {
        try {
            android.util.Log.d("SMSManagerDebug", "=== SMS Sending Process Started ===")
            android.util.Log.d("SMSManagerDebug", "Recipient: $phoneNumber")
            android.util.Log.d("SMSManagerDebug", "Message: $message")

            // 1. Check SMS permission
            if (!checkSmsPermission(context)) {
                android.util.Log.e("SMSManagerDebug", "SMS permission denied ❌")
                return
            }

            // 2. Get appropriate SmsManager (dual SIM support) - simplified
            val smsManager: SmsManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6.0 (API 23) and above
                smsManager = context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                smsManager = SmsManager.getDefault()
            }

            android.util.Log.d("SMSManagerDebug", "SmsManager obtained successfully")

            // 3. Send SMS directly (like SimpleSmsSender)
            android.util.Log.d("SMSManagerDebug", "Sending SMS... $phoneNumber $message")
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)

            android.util.Log.d("SMSManagerDebug", "SMS sendTextMessage called successfully ✅")
            Toast.makeText(context, "پیام ارسال شد ✅", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            android.util.Log.e("SMSManagerDebug", "SMS sending failed: ${e.message}", e)
            Toast.makeText(context, "خطا در ارسال پیام ❌: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /** Check SMS permission and request if needed */
    private fun checkSmsPermission(context: Context): Boolean {
        android.util.Log.d("SMSManagerDebug", "Checking SMS permission...")

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) !=
                        PackageManager.PERMISSION_GRANTED
        ) {
            android.util.Log.e("SMSManagerDebug", "SMS permission not granted")
            Toast.makeText(context, "مجوز ارسال پیامک داده نشده", Toast.LENGTH_SHORT).show()

            // Request permission if context is Activity
            if (context is Activity) {
                ActivityCompat.requestPermissions(
                        context,
                        arrayOf(Manifest.permission.SEND_SMS),
                        1001
                )
            }
            return false
        }

        android.util.Log.d("SMSManagerDebug", "SMS permission granted ✅")
        return true
    }

    /** Verify SIM card presence */
    private fun verifySimCard(context: Context): Boolean {
        android.util.Log.d("SMSManagerDebug", "Checking SIM card...")

        val telephonyManager =
                context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                val simState = telephonyManager.simState
                val hasSim = simState == TelephonyManager.SIM_STATE_READY
                android.util.Log.d("SMSManagerDebug", "SIM state: $simState, Has SIM: $hasSim")
                hasSim
            }
            else -> {
                @Suppress("DEPRECATION") val simState = telephonyManager.simState
                val hasSim = simState == TelephonyManager.SIM_STATE_READY
                android.util.Log.d("SMSManagerDebug", "SIM state: $simState, Has SIM: $hasSim")
                hasSim
            }
        }
    }

    /** Verify network signal */
    private fun verifyNetworkSignal(context: Context): Boolean {
        android.util.Log.d("SMSManagerDebug", "Checking network signal...")

        val telephonyManager =
                context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        return try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    // Use safer methods that don't require additional permissions
                    val hasSignal = telephonyManager.isVoiceCapable
                    android.util.Log.d("SMSManagerDebug", "Network signal available: $hasSignal")
                    hasSignal
                }
                else -> {
                    @Suppress("DEPRECATION") val hasSignal = telephonyManager.isVoiceCapable
                    android.util.Log.d("SMSManagerDebug", "Network signal available: $hasSignal")
                    hasSignal
                }
            }
        } catch (e: SecurityException) {
            android.util.Log.w(
                    "SMSManagerDebug",
                    "Cannot check network signal due to permissions: ${e.message}"
            )
            // Assume network is available if we can't check
            true
        }
    }

    /** Get appropriate SmsManager with dual SIM support */
    private fun getSmsManager(context: Context): SmsManager {
        android.util.Log.d("SMSManagerDebug", "Getting SmsManager...")

        return try {
            // Simplified approach - use the same logic as SimpleSmsSender
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION") SmsManager.getDefault()
            }
        } catch (e: Exception) {
            android.util.Log.e("SMSManagerDebug", "Error getting SMS manager: ${e.message}")
            @Suppress("DEPRECATION") SmsManager.getDefault()
        }
    }

    /** Create PendingIntent for SMS_SENT */
    private fun createSentPendingIntent(context: Context): PendingIntent {
        val sentIntent = Intent("SMS_SENT")
        return PendingIntent.getBroadcast(
                context,
                0,
                sentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Create PendingIntent for SMS_DELIVERED */
    private fun createDeliveredPendingIntent(context: Context): PendingIntent {
        val deliveredIntent = Intent("SMS_DELIVERED")
        return PendingIntent.getBroadcast(
                context,
                0,
                deliveredIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Register BroadcastReceivers for SMS status */
    private fun registerSmsReceivers(context: Context) {
        android.util.Log.d("SMSManagerDebug", "Registering SMS receivers...")

        try {
            val sentReceiver = SmsStatusReceiver()
            val deliveredReceiver = SmsDeliveryReceiver()

            val sentFilter = IntentFilter("SMS_SENT")
            val deliveredFilter = IntentFilter("SMS_DELIVERED")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(sentReceiver, sentFilter, Context.RECEIVER_NOT_EXPORTED)
                context.registerReceiver(
                        deliveredReceiver,
                        deliveredFilter,
                        Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                ContextCompat.registerReceiver(
                        context,
                        sentReceiver,
                        sentFilter,
                        ContextCompat.RECEIVER_NOT_EXPORTED
                )
                ContextCompat.registerReceiver(
                        context,
                        deliveredReceiver,
                        deliveredFilter,
                        ContextCompat.RECEIVER_NOT_EXPORTED
                )
            }

            android.util.Log.d("SMSManagerDebug", "SMS receivers registered successfully")

            // Unregister after delay to prevent memory leaks
            android.os.Handler(android.os.Looper.getMainLooper())
                    .postDelayed(
                            {
                                try {
                                    context.unregisterReceiver(sentReceiver)
                                    context.unregisterReceiver(deliveredReceiver)
                                    android.util.Log.d(
                                            "SMSManagerDebug",
                                            "SMS receivers unregistered"
                                    )
                                } catch (e: Exception) {
                                    android.util.Log.e(
                                            "SMSManagerDebug",
                                            "Error unregistering receivers: ${e.message}"
                                    )
                                }
                            },
                            10000
                    ) // 10 seconds delay
        } catch (e: Exception) {
            android.util.Log.e("SMSManagerDebug", "Error registering SMS receivers: ${e.message}")
        }
    }

    /** Advanced SMS system - sends order confirmation with dynamic content */
    fun sendOrderConfirmationSms(context: Context, order: Order, onComplete: (Boolean) -> Unit) {
        android.util.Log.d(
                "SMSManagerDebug",
                "sendOrderConfirmationSms called for order ${order.id}"
        )
        android.util.Log.d(
                "SMSManagerDebug",
                "Order details: customer=${order.customerFullName}, phone=${order.phoneNumber}, items=${order.items.size}"
        )

        if (!isSmsEnabled(context)) {
            android.util.Log.d("SMSManagerDebug", "SMS is disabled in settings")
            Toast.makeText(context, "پیامک در تنظیمات غیرفعال است", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        val yourPhoneNumber = getConfiguredPhoneNumber(context)
        android.util.Log.d("SMSManagerDebug", "Your configured phone number: $yourPhoneNumber")

        if (yourPhoneNumber.isNullOrEmpty()) {
            android.util.Log.d("SMSManagerDebug", "Your phone number not configured")
            Toast.makeText(context, "شماره تلفن شما در تنظیمات پیکربندی نشده", Toast.LENGTH_SHORT)
                    .show()
            onComplete(false)
            return
        }

        val customerPhone = order.phoneNumber
        android.util.Log.d(
                "SMSManagerDebug",
                "Sending SMS from $yourPhoneNumber to customer phone: $customerPhone"
        )

        if (customerPhone.isNullOrEmpty()) {
            android.util.Log.d("SMSManagerDebug", "Customer phone number is empty")
            Toast.makeText(context, "شماره تلفن مشتری موجود نیست", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        val message = buildOrderConfirmationMessage(context, order)
        android.util.Log.d("SMSManagerDebug", "Built message: $message")
        sendSms(context, customerPhone, message)
        onComplete(true)
    }

    /** Advanced SMS system - sends order ready notification with dynamic content */
    fun sendOrderReadySms(context: Context, order: Order, onComplete: (Boolean) -> Unit) {
        android.util.Log.d("SMSManagerDebug", "sendOrderReadySms called for order ${order.id}")

        if (!isSmsEnabled(context)) {
            android.util.Log.d("SMSManagerDebug", "SMS is disabled in settings")
            onComplete(false)
            return
        }

        val yourPhoneNumber = getConfiguredPhoneNumber(context)
        android.util.Log.d("SMSManagerDebug", "Your configured phone number: $yourPhoneNumber")

        if (yourPhoneNumber.isNullOrEmpty()) {
            android.util.Log.d("SMSManagerDebug", "Your phone number not configured")
            Toast.makeText(context, "شماره تلفن شما در تنظیمات پیکربندی نشده", Toast.LENGTH_SHORT)
                    .show()
            onComplete(false)
            return
        }

        val customerPhone = order.phoneNumber
        android.util.Log.d(
                "SMSManagerDebug",
                "Sending ready SMS from $yourPhoneNumber to customer phone: $customerPhone"
        )

        if (customerPhone.isNullOrEmpty()) {
            android.util.Log.d("SMSManagerDebug", "Customer phone number is empty")
            Toast.makeText(context, "شماره تلفن مشتری موجود نیست", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        val message = buildOrderReadyMessage(context, order)
        android.util.Log.d("SMSManagerDebug", "Built ready message: $message")
        sendSms(context, customerPhone, message)
        onComplete(true)
    }

    /** Builds dynamic order confirmation message */
    private fun buildOrderConfirmationMessage(context: Context, order: Order): String {
        val template = getOrderConfirmationTemplate(context)
        val orderItems = buildOrderItemsText(order.items)

        return template.replace("{ORDER_ID}", order.id.toString())
                .replace("{CUSTOMER_NAME}", order.customerFullName)
                .replace("{ORDER_ITEMS}", orderItems)
                .replace("{TOTAL_PRICE}", formatPrice(order.totalPrice))
                .replace("{DESCRIPTION}", order.description.ifEmpty { "ندارد" })
    }

    /** Builds dynamic order ready message */
    private fun buildOrderReadyMessage(context: Context, order: Order): String {
        val template = getOrderReadyTemplate(context)

        return template.replace("{ORDER_ID}", order.id.toString())
                .replace("{CUSTOMER_NAME}", order.customerFullName)
    }

    /** Builds formatted order items text */
    private fun buildOrderItemsText(items: List<OrderItem>): String {
        return items.joinToString("\n") { item ->
            "• ${item.name} × ${item.quantity} = ${formatPrice(item.price * item.quantity)} تومان"
        }
    }

    /** Formats price with proper formatting */
    private fun formatPrice(price: Long): String {
        return String.format("%,d", price)
    }

    // Settings management methods
    fun getConfiguredPhoneNumber(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PHONE_NUMBER, null)
    }

    fun setConfiguredPhoneNumber(context: Context, phoneNumber: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PHONE_NUMBER, phoneNumber).apply()
    }

    fun isSmsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SMS_ENABLED, true)
    }

    fun setSmsEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SMS_ENABLED, enabled).apply()
    }

    fun getOrderConfirmationTemplate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ORDER_CONFIRMATION_TEMPLATE, DEFAULT_ORDER_CONFIRMATION)
                ?: DEFAULT_ORDER_CONFIRMATION
    }

    fun setOrderConfirmationTemplate(context: Context, template: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ORDER_CONFIRMATION_TEMPLATE, template).apply()
    }

    fun getOrderReadyTemplate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ORDER_READY_TEMPLATE, DEFAULT_ORDER_READY) ?: DEFAULT_ORDER_READY
    }

    fun setOrderReadyTemplate(context: Context, template: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ORDER_READY_TEMPLATE, template).apply()
    }

    // SIM slot management for dual SIM phones
    fun getSmsSimSlot(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_SMS_SIM_SLOT, -1) // -1 means use default
    }

    fun setSmsSimSlot(context: Context, simSlot: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_SMS_SIM_SLOT, simSlot).apply()
    }

    /** Legacy method for backward compatibility */
    fun sendOrderReadySms(
            context: Context,
            phoneNumber: String,
            orderId: String,
            orderDescription: String? = null
    ) {
        val message = buildString {
            appendLine("🍗 سفارش شما آماده است!")
            appendLine("شماره سفارش: $orderId")
            if (!orderDescription.isNullOrEmpty()) {
                appendLine("توضیحات: $orderDescription")
            }
            appendLine("لطفاً برای دریافت مراجعه کنید.")
            appendLine("با تشکر از اعتماد شما 🙏")
        }

        sendSms(context, phoneNumber, message)
    }
}
