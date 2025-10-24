package com.example.chikoorder.ui.orders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.chikoorder.data.models.Order
import com.example.chikoorder.databinding.ItemOrderRowBinding
import com.example.chikoorder.utils.PriceFormatter
import com.example.chikoorder.utils.SimpleSmsSender

class OrdersAdapter(
        private val items: MutableList<Order>,
        private val context: Context,
        private val onReady: (Long) -> Unit
) : RecyclerView.Adapter<OrdersAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding =
                ItemOrderRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateOrders(newOrders: MutableList<Order>) {
        items.clear()
        items.addAll(newOrders)
        // Debug log to verify order data
        android.util.Log.d("OrdersAdapter", "Updated with ${newOrders.size} orders")
        newOrders.forEach { order ->
            android.util.Log.d(
                    "OrdersAdapter",
                    "Order #${order.id}: ${order.customerFullName}, Items: ${order.items.size}, Total: ${order.totalPrice}"
            )
        }
        notifyDataSetChanged()
    }

    inner class VH(private val binding: ItemOrderRowBinding) :
            RecyclerView.ViewHolder(binding.root) {
        fun bind(o: Order) {
            binding.tvOrderHeader.text = "فیش #${o.id} | ${o.customerFullName}"
            val summary = o.items.joinToString(", ") { "${it.name} × ${it.quantity}" }
            binding.tvOrderSummary.text = summary

            // ترجمه وضعیت به فارسی و تنظیم رنگ
            val (statusText, statusColor) =
                    when (o.status) {
                        "preparing" -> "در حال آماده‌سازی" to android.graphics.Color.RED
                        "ready" -> "آماده" to android.graphics.Color.GREEN
                        else -> o.status to android.graphics.Color.BLACK
                    }
            binding.tvOrderStatus.text = "وضعیت: $statusText"
            binding.tvOrderStatus.setTextColor(statusColor)
            binding.tvOrderPrice.text = PriceFormatter.formatWithCurrency(o.totalPrice)

            // نمایش توضیحات اگر وجود داشته باشد
            if (o.description.isNotEmpty()) {
                binding.tvOrderDescription.text = "توضیحات: ${o.description}"
                binding.tvOrderDescription.visibility = View.VISIBLE
            } else {
                binding.tvOrderDescription.visibility = View.GONE
            }

            binding.btnMarkReady.setOnClickListener {
                // Mark order as ready
                onReady(o.id)

                // Send SMS notification to customer using SimpleSmsSender
                android.util.Log.d("OrdersAdapter", "=== ORDER READY SMS ===")
                android.util.Log.d(
                        "OrdersAdapter",
                        "Order ID: ${o.id}, Customer: ${o.customerFullName}, Phone: ${o.phoneNumber}"
                )
                val message = "سفارش شما آماده است! \nبرای دریافت مراجعه کنید.\n شماره: ${o.id}"
                android.util.Log.d("OrdersAdapter", "SMS Message: $message")
                SimpleSmsSender.sendSms(o.phoneNumber, message)
                android.util.Log.d("OrdersAdapter", "SMS sent successfully for order ${o.id} ✅")
            }
            binding.btnMarkReady.visibility =
                    if (o.status == "preparing") View.VISIBLE else View.GONE
        }
    }
}
