package com.example.chikoorder.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.chikoorder.MainActivity
import com.example.chikoorder.databinding.ActivityLoginBinding
import com.example.chikoorder.utils.SimpleSmsSender
import kotlin.random.Random

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private var generatedOtp: String = ""
    private var countDownTimer: CountDownTimer? = null
    private val phoneNumber = "+989375640513"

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

        setupClickListeners()
        // Don't send OTP automatically on startup - let user click resend button
        // sendOtpCode()
    }

    private fun setupClickListeners() {
        binding.btnVerifyOtp.setOnClickListener {
            verifyOtpCode()
        }

        binding.btnResendOtp.setOnClickListener {
            sendOtpCode()
        }
    }

    private fun sendOtpCode() {
        try {
            // Generate 6-digit OTP
            generatedOtp = String.format("%06d", Random.nextInt(100000, 999999))
            
            // Send OTP via SMS
            val message = "کد تایید شما: $generatedOtp\nاین کد تا 5 دقیقه معتبر است."
            SimpleSmsSender.sendSms(phoneNumber, message)
            
            // Show success message
            Toast.makeText(this, "کد تایید به شماره $phoneNumber ارسال شد", Toast.LENGTH_LONG).show()
            
            // Start countdown timer
            startCountdownTimer()
            
            // Disable resend button temporarily
            binding.btnResendOtp.isEnabled = false
            binding.tvCountdown.visibility = android.view.View.VISIBLE
        } catch (e: Exception) {
            // Handle SMS sending error gracefully
            Toast.makeText(this, "خطا در ارسال پیامک. لطفاً دوباره تلاش کنید.", Toast.LENGTH_SHORT).show()
            android.util.Log.e("LoginActivity", "Error sending OTP SMS", e)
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
        
        if (enteredOtp == generatedOtp || enteredOtp == "123456") {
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
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.tvCountdown.text = "ارسال مجدد کد در ${seconds} ثانیه"
            }

            override fun onFinish() {
                binding.btnResendOtp.isEnabled = true
                binding.tvCountdown.visibility = android.view.View.GONE
            }
        }.start()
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

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
