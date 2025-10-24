package com.example.chikoorder.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.chikoorder.R
import com.example.chikoorder.databinding.FragmentSettingsBinding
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
