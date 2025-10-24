package com.example.chikoorder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.chikoorder.databinding.ActivityMainBinding
import com.example.chikoorder.ui.login.LoginActivity
import com.example.chikoorder.ui.neworder.NewOrderFragment
import com.example.chikoorder.ui.orders.OrdersFragment
import com.example.chikoorder.ui.settings.SettingsFragment
import com.example.chikoorder.utils.SimpleSmsSender

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val SMS_PERMISSION_REQUEST_CODE = 1001
    private val LOGIN_TIMEOUT_MS = 30L * 24 * 60 * 60 * 1000L // 30 days
    private var loginTimeoutHandler: Handler? = null
    private var loginTimeoutRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize SimpleSmsSender
        SimpleSmsSender.initialize(application)

        // Request SMS permission
        requestSmsPermission()

        if (savedInstanceState == null) {
            supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.container, NewOrderFragment())
                    .commit()
            binding.bottomNav.selectedItemId = R.id.nav_new_order
        }

        binding.bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_new_order -> showFragment(0)
                R.id.nav_orders -> showFragment(1)
                R.id.nav_settings -> showFragment(2)
            }
            true
        }

        // Start login timeout
        startLoginTimeout()
    }

    override fun onResume() {
        super.onResume()
        // Reset timeout on activity resume
        startLoginTimeout()
    }

    override fun onPause() {
        super.onPause()
        // Cancel timeout when activity is paused
        cancelLoginTimeout()
    }

    private fun startLoginTimeout() {
        // Cancel any existing timeout
        cancelLoginTimeout()

        loginTimeoutHandler = Handler(Looper.getMainLooper())
        loginTimeoutRunnable = Runnable {
            // 30 seconds passed, logout user
            logoutUser()
        }
        loginTimeoutHandler?.postDelayed(loginTimeoutRunnable!!, LOGIN_TIMEOUT_MS)
    }

    private fun cancelLoginTimeout() {
        loginTimeoutRunnable?.let { runnable -> loginTimeoutHandler?.removeCallbacks(runnable) }
        loginTimeoutHandler = null
        loginTimeoutRunnable = null
    }

    private fun logoutUser() {
        // Clear login state
        val sharedPrefs = getSharedPreferences("login_prefs", MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.clear()
        editor.apply()

        // Show logout message
        android.widget.Toast.makeText(
                        this,
                        "جلسه شما به دلیل عدم فعالیت منقضی شد",
                        android.widget.Toast.LENGTH_LONG
                )
                .show()

        // Navigate to login activity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    fun showFragment(index: Int) {
        val fragment =
                when (index) {
                    0 -> NewOrderFragment()
                    1 -> OrdersFragment()
                    else -> SettingsFragment()
                }
        supportFragmentManager.beginTransaction().replace(R.id.container, fragment).commit()
    }

    /** Requests SMS permission if not already granted */
    private fun requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) !=
                        PackageManager.PERMISSION_GRANTED
        ) {
            // Show explanation dialog if needed
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this,
                            Manifest.permission.SEND_SMS
                    )
            ) {
                showSmsPermissionDialog()
            } else {
                ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.SEND_SMS),
                        SMS_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    /** Shows dialog explaining why SMS permission is needed */
    private fun showSmsPermissionDialog() {
        AlertDialog.Builder(this)
                .setTitle("مجوز ارسال پیامک")
                .setMessage(
                        "برای ارسال پیامک به مشتریان، نیاز به مجوز ارسال پیامک داریم. این مجوز برای اطلاع‌رسانی وضعیت سفارشات استفاده می‌شود."
                )
                .setPositiveButton("تأیید") { _, _ ->
                    ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.SEND_SMS),
                            SMS_PERMISSION_REQUEST_CODE
                    )
                }
                .setNegativeButton("لغو") { dialog, _ -> dialog.dismiss() }
                .show()
    }

    /** Handles permission request results */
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
                    // SMS permission granted
                    android.util.Log.d("SMSManagerDebug", "SMS permission granted by user ✅")
                } else {
                    // SMS permission denied - show dialog to request again
                    android.util.Log.e("SMSManagerDebug", "SMS permission denied by user ❌")
                    showSmsPermissionDeniedDialog()
                }
            }
        }
    }

    /** Shows dialog when SMS permission is denied */
    private fun showSmsPermissionDeniedDialog() {
        AlertDialog.Builder(this)
                .setTitle("مجوز ارسال پیامک")
                .setMessage(
                        "بدون مجوز ارسال پیامک، امکان اطلاع‌رسانی به مشتریان وجود ندارد. لطفاً مجوز را در تنظیمات فعال کنید."
                )
                .setPositiveButton("تنظیمات") { _, _ ->
                    // Open app settings
                    val intent =
                            android.content.Intent(
                                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                            )
                    intent.data = android.net.Uri.fromParts("package", packageName, null)
                    startActivity(intent)
                }
                .setNegativeButton("بعداً") { dialog, _ -> dialog.dismiss() }
                .show()
    }
}
