package com.example.chikoorder.ui.neworder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chikoorder.MainActivity
import com.example.chikoorder.databinding.FragmentNewOrderBinding

class NewOrderFragment : Fragment() {
    private lateinit var vm: NewOrderViewModel
    private var _binding: FragmentNewOrderBinding? = null
    private val binding
        get() = _binding!!

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm =
                ViewModelProvider(
                        this,
                        ViewModelProvider.AndroidViewModelFactory(requireActivity().application)
                )[NewOrderViewModel::class.java]

        // setup menu list
        val adapter = MenuAdapter(vm.getMenu())
        binding.recyclerMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMenu.adapter = adapter

        binding.btnRegisterOrder.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            if (fullName.isEmpty()) {
                Toast.makeText(
                                requireContext(),
                                "نام و نام‌خانوادگی را وارد کنید",
                                Toast.LENGTH_SHORT
                        )
                        .show()
                return@setOnClickListener
            }
            if (phone.length < 9) {
                Toast.makeText(requireContext(), "شماره تلفن نامعتبر است", Toast.LENGTH_SHORT)
                        .show()
                return@setOnClickListener
            }

            // collect selected items from adapter
            val items = adapter.getSelectedItems()
            if (items.isEmpty()) {
                Toast.makeText(requireContext(), "هیچ غذایی انتخاب نشده", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.registerOrder(fullName, phone, items, description) { sent, id ->
                requireActivity().runOnUiThread {
                    if (sent)
                            Toast.makeText(
                                            requireContext(),
                                            "سفارش ثبت شد (فیش #$id) — پیامک ارسال شد",
                                            Toast.LENGTH_LONG
                                    )
                                    .show()
                    else
                            Toast.makeText(
                                            requireContext(),
                                            "سفارش ثبت شد (فیش #$id) — اما ارسال پیامک موفق نبود",
                                            Toast.LENGTH_LONG
                                    )
                                    .show()

                    // Clear the form and selection after successful order
                    binding.etFullName.text?.clear()
                    binding.etPhone.text?.clear()
                    binding.etDescription.text?.clear()
                    adapter.clearSelection()
                    binding.tvTotal.text = "جمع کل: ${formatPrice(0)} تومان"

                    (activity as? MainActivity)?.showFragment(1)
                }
            }
        }

        // total calculation observer
        adapter.onQuantityChanged = { total ->
            binding.tvTotal.text = "جمع کل: ${formatPrice(total)} تومان"
        }
    }

    override fun onResume() {
        super.onResume()
        // Don't recreate adapter to preserve selection state
        // Just refresh the menu data if needed
        if (binding.recyclerMenu.adapter == null) {
            val adapter = MenuAdapter(vm.getMenu())
            binding.recyclerMenu.adapter = adapter
            adapter.onQuantityChanged = { total ->
                binding.tvTotal.text = "جمع کل: ${formatPrice(total)} تومان"
            }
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
