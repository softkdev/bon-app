package com.example.chikoorder.ui.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.chikoorder.R
import com.example.chikoorder.databinding.FragmentSettingsBinding
import com.example.chikoorder.ui.login.LoginActivity
import com.example.chikoorder.ui.menu.MenuManagementActivity

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding
        get() = _binding!!
    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel =
                ViewModelProvider(
                        this,
                        ViewModelProvider.AndroidViewModelFactory(requireActivity().application)
                )[SettingsViewModel::class.java]

        setupClickListeners()
        loadDailyReport()
        loadDetailedReport()
    }

    private fun setupClickListeners() {
        binding.btnManageMenu.setOnClickListener {
            // Navigate to menu management
            val intent =
                    android.content.Intent(requireContext(), MenuManagementActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener { showLogoutDialog() }
    }

    private fun loadDailyReport() {
        viewModel.getDailySales { total ->
            binding.tvDailyReport.text = "گزارش فروش امروز: ${formatPrice(total)} تومان"
        }
    }

    private fun loadDetailedReport() {
        viewModel.getDetailedDailySales { report ->
            val tvDetailedReport =
                    view?.findViewById<android.widget.TextView>(R.id.tvDetailedReport)
            val tvItemBreakdown = view?.findViewById<android.widget.TextView>(R.id.tvItemBreakdown)

            tvDetailedReport?.text = "جزئیات فروش امروز (${report.totalOrders} سفارش):"

            val reportText = buildString {
                appendLine("📊 خلاصه کلی:")
                appendLine("• مجموع فروش: ${formatPrice(report.totalSales)} تومان")
                appendLine("• تعداد سفارشات: ${report.totalOrders}")
                appendLine("")

                if (report.itemBreakdown.isNotEmpty()) {
                    appendLine("📋 جزئیات محصولات:")
                    report.itemBreakdown.forEachIndexed { index, item ->
                        appendLine("${index + 1}. ${item.itemName}")
                        appendLine("   • تعداد: ${item.totalQuantity} عدد")
                        appendLine("   • مجموع فروش: ${formatPrice(item.totalRevenue)} تومان")
                        appendLine("   • قیمت متوسط: ${formatPrice(item.averagePrice)} تومان")
                        appendLine("")
                    }
                } else {
                    appendLine("📋 هیچ فروشی ثبت نشده است")
                }
            }

            tvItemBreakdown?.text = reportText
        }
    }

    private fun formatPrice(price: Long): String {
        return String.format("%,d", price)
    }

    private fun showLogoutDialog() {
        val dialog =
                AlertDialog.Builder(requireContext())
                        .setTitle("خروج از حساب کاربری")
                        .setMessage("آیا مطمئن هستید که می‌خواهید از حساب کاربری خود خارج شوید؟")
                        .setPositiveButton("بله، خروج") { _, _ -> performLogout() }
                        .setNegativeButton("انصراف") { dialog, _ -> dialog.dismiss() }
                        .create()

        dialog.show()

        // Style the buttons after showing the dialog
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.let { button ->
            button.setTextColor(android.graphics.Color.RED)
            button.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            button.setPadding(32, 16, 32, 16)
            button.textSize = 16f
        }

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.let { button ->
            button.setTextColor(android.graphics.Color.BLUE)
            button.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            button.setPadding(32, 16, 32, 16)
            button.textSize = 16f
        }
    }

    private fun performLogout() {
        // Clear login state
        val sharedPrefs = requireContext().getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.clear()
        editor.apply()

        // Show logout message
        Toast.makeText(requireContext(), "با موفقیت از حساب کاربری خارج شدید", Toast.LENGTH_SHORT)
                .show()

        // Navigate to login activity
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        // Finish the current activity
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
