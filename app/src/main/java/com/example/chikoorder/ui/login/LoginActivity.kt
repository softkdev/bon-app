package com.example.chikoorder.ui.login

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.chikoorder.MainActivity
import com.example.chikoorder.databinding.ActivityLoginBinding
import com.example.chikoorder.utils.SimpleSmsSender
import kotlin.random.Random

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private var generatedOtp: String = ""
    private var countDownTimer: CountDownTimer? = null
    private val phoneNumber = "+989375640513"
    private val SMS_PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize SimpleSmsSender
        SimpleSmsSender.initialize(application)

        // Check if user is already logged in
        if (isUserLoggedIn()) {
            startMainActivity()
            return
        }

        // Request SMS permission on first app open
        requestSmsPermission()

        setupClickListeners()
        // Don't send OTP automatically on startup - let user click resend button
        // sendOtpCode()
    }

    private fun setupClickListeners() {
        binding.btnVerifyOtp.setOnClickListener { verifyOtpCode() }

        binding.btnSendOtpToAdmin.setOnClickListener {
            sendOtpToAdmin()
            // Hide admin button and show resend button
            binding.btnSendOtpToAdmin.visibility = android.view.View.GONE
            binding.btnResendOtp.visibility = android.view.View.VISIBLE
        }

        binding.btnResendOtp.setOnClickListener { sendOtpCode() }

        // Initially hide resend button, show admin button
        binding.btnResendOtp.visibility = android.view.View.GONE
        binding.btnSendOtpToAdmin.visibility = android.view.View.VISIBLE
    }

    private fun sendOtpCode() {
        try {
            // Generate 6-digit OTP
            generatedOtp = String.format("%06d", Random.nextInt(100000, 999999))

            // Send OTP via SMS
            val message = "کد تایید شما: $generatedOtp\nاین کد تا 5 دقیقه معتبر است."
            SimpleSmsSender.sendSms(phoneNumber, message)

            // Show success message
            Toast.makeText(this, "کد تایید به شماره $phoneNumber ارسال شد", Toast.LENGTH_LONG)
                    .show()

            // Start countdown timer
            startCountdownTimer()

            // Disable resend button temporarily
            binding.btnResendOtp.isEnabled = false
            binding.tvCountdown.visibility = android.view.View.VISIBLE
        } catch (e: Exception) {
            // Handle SMS sending error gracefully
            Toast.makeText(this, "خطا در ارسال پیامک. لطفاً دوباره تلاش کنید.", Toast.LENGTH_SHORT)
                    .show()
            android.util.Log.e("LoginActivity", "Error sending OTP SMS", e)
        }
    }

    private fun sendOtpToAdmin() {
        try {
            // Generate 6-digit OTP for admin
            generatedOtp = String.format("%06d", Random.nextInt(100000, 999999))

            // Send OTP via SMS to admin
            val message = "کد تایید ادمین: $generatedOtp\nاین کد برای ورود اولیه به سیستم است."
            SimpleSmsSender.sendSms(phoneNumber, message)

            // Show success message
            Toast.makeText(this, "کد تایید ادمین به شماره $phoneNumber ارسال شد", Toast.LENGTH_LONG)
                    .show()

            // Start countdown timer
            startCountdownTimer()

            // Disable resend button temporarily (admin button is already hidden)
            binding.btnResendOtp.isEnabled = false
            binding.tvCountdown.visibility = android.view.View.VISIBLE
        } catch (e: Exception) {
            // Handle SMS sending error gracefully
            Toast.makeText(
                            this,
                            "خطا در ارسال پیامک ادمین. لطفاً دوباره تلاش کنید.",
                            Toast.LENGTH_SHORT
                    )
                    .show()
            android.util.Log.e("LoginActivity", "Error sending admin OTP SMS", e)
        }
    }

    private fun verifyOtpCode() {
        val enteredOtp = binding.etOtpCode.text.toString().trim()

        if (enteredOtp.isEmpty()) {
            Toast.makeText(this, "لطفاً کد تایید را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }

        if (enteredOtp.length != 6) {
            Toast.makeText(this, "کد تایید باید ۶ رقمی باشد", Toast.LENGTH_SHORT).show()
            return
        }

        if (enteredOtp == generatedOtp) {
            // OTP is correct, save login state
            saveLoginState()
            Toast.makeText(this, "ورود موفقیت‌آمیز!", Toast.LENGTH_SHORT).show()
            startMainActivity()
        } else {
            Toast.makeText(this, "کد تایید اشتباه است", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startCountdownTimer() {
        countDownTimer?.cancel()
        countDownTimer =
                object : CountDownTimer(60000, 1000) {
                            override fun onTick(millisUntilFinished: Long) {
                                val seconds = millisUntilFinished / 1000
                                binding.tvCountdown.text = "ارسال مجدد کد در ${seconds} ثانیه"
                            }

                            override fun onFinish() {
                                // Only enable resend button (admin button is hidden after first
                                // click)
                                binding.btnResendOtp.isEnabled = true
                                binding.tvCountdown.visibility = android.view.View.GONE
                            }
                        }
                        .start()
    }

    private fun saveLoginState() {
        val sharedPrefs = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.putBoolean("is_logged_in", true)
        editor.putLong("login_time", System.currentTimeMillis())
        editor.apply()
    }

    private fun isUserLoggedIn(): Boolean {
        val sharedPrefs = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_logged_in", false)
    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.SEND_SMS) !=
                        PackageManager.PERMISSION_GRANTED
        ) {

            // Show explanation dialog
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this,
                            android.Manifest.permission.SEND_SMS
                    )
            ) {
                showSmsPermissionDialog()
            } else {
                // Request permission directly
                ActivityCompat.requestPermissions(
                        this,
                        arrayOf(android.Manifest.permission.SEND_SMS),
                        SMS_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    private fun showSmsPermissionDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("مجوز ارسال پیامک")
                .setMessage(
                        "برای ارسال کد تایید به شماره 09375640513، نیاز به مجوز ارسال پیامک داریم."
                )
                .setPositiveButton("تایید") { _, _ ->
                    ActivityCompat.requestPermissions(
                            this,
                            arrayOf(android.Manifest.permission.SEND_SMS),
                            SMS_PERMISSION_REQUEST_CODE
                    )
                }
                .setNegativeButton("انصراف") { _, _ ->
                    Toast.makeText(
                                    this,
                                    "بدون مجوز پیامک، امکان ارسال کد تایید وجود ندارد",
                                    Toast.LENGTH_LONG
                            )
                            .show()
                }
                .show()
    }

    override fun onRequestPermissionsResult(
            requestCode: Int,
            permissions: Array<out String>,
            grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            SMS_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() &&
                                grantResults[0] == PackageManager.PERMISSION_GRANTED
                ) {
                    Toast.makeText(this, "مجوز ارسال پیامک تایید شد", Toast.LENGTH_SHORT).show()
                } else {
                    showSmsPermissionDeniedDialog()
                }
            }
        }
    }

    private fun showSmsPermissionDeniedDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("مجوز ارسال پیامک")
                .setMessage(
                        "برای استفاده از برنامه، نیاز به مجوز ارسال پیامک داریم. لطفاً در تنظیمات برنامه، مجوز ارسال پیامک را فعال کنید."
                )
                .setPositiveButton("تنظیمات") { _, _ ->
                    val intent =
                            android.content.Intent(
                                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                            )
                    intent.data = android.net.Uri.fromParts("package", packageName, null)
                    startActivity(intent)
                }
                .setNegativeButton("انصراف") { _, _ ->
                    Toast.makeText(
                                    this,
                                    "بدون مجوز پیامک، امکان استفاده از برنامه وجود ندارد",
                                    Toast.LENGTH_LONG
                            )
                            .show()
                }
                .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
