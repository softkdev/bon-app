package com.example.chikoorder.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chikoorder.databinding.FragmentOrdersBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OrdersFragment : Fragment() {
    private lateinit var vm: OrdersViewModel
    private val scope = CoroutineScope(Dispatchers.Main)
    private var _binding: FragmentOrdersBinding? = null
    private val binding
        get() = _binding!!
    private var adapter: OrdersAdapter? = null

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm =
                ViewModelProvider(
                        this,
                        ViewModelProvider.AndroidViewModelFactory(requireActivity().application)
                )[OrdersViewModel::class.java]
        binding.recyclerOrders.layoutManager = LinearLayoutManager(requireContext())

        // Initialize adapter once
        adapter =
                OrdersAdapter(mutableListOf(), requireContext()) { orderId ->
                    vm.markReady(orderId) { sent ->
                        requireActivity().runOnUiThread {
                            if (sent)
                                    Toast.makeText(
                                                    requireContext(),
                                                    "پیامک ارسال شد و سفارش آماده شد",
                                                    Toast.LENGTH_SHORT
                                            )
                                            .show()
                            else
                                    Toast.makeText(
                                                    requireContext(),
                                                    "سفارش آماده شد اما ارسال پیامک موفق نبود",
                                                    Toast.LENGTH_SHORT
                                            )
                                            .show()
                            loadOrders()
                        }
                    }
                }
        binding.recyclerOrders.adapter = adapter

        loadOrders()
    }

    private fun loadOrders() {
        scope.launch {
            val orders = vm.getAllOrders()
            adapter?.let { adapter ->
                // Update the existing adapter with new data
                adapter.updateOrders(orders.toMutableList())
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
