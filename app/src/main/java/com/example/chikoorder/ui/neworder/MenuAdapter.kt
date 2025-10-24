package com.example.chikoorder.ui.neworder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.chikoorder.data.models.MenuItem
import com.example.chikoorder.data.models.OrderItem
import com.example.chikoorder.databinding.ItemMenuRowBinding

class MenuAdapter(private val items: List<MenuItem>) : RecyclerView.Adapter<MenuAdapter.VH>() {
    private val quantities = mutableMapOf<Long, Int>()
    var onQuantityChanged: ((Long) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMenuRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        holder.bind(it)
    }

    override fun getItemCount(): Int = items.size

    fun getSelectedItems(): List<OrderItem> {
        val selectedItems =
                items.mapNotNull { menuItem ->
                    val q = quantities[menuItem.id] ?: 0
                    if (q > 0) {
                        OrderItem(
                                menuId = menuItem.id,
                                name = menuItem.name,
                                price = menuItem.price,
                                quantity = q
                        )
                    } else null
                }
        // Debug log to verify no duplicates
        android.util.Log.d("MenuAdapter", "Selected items: ${selectedItems.size} items")
        selectedItems.forEach { item ->
            android.util.Log.d("MenuAdapter", "Item: ${item.name} x${item.quantity}")
        }
        return selectedItems
    }

    fun clearSelection() {
        quantities.clear()
        notifyDataSetChanged()
    }

    inner class VH(private val binding: ItemMenuRowBinding) :
            RecyclerView.ViewHolder(binding.root) {

        private var currentMenuItem: MenuItem? = null

        init {
            // Set click listeners once in init
            binding.btnPlus.setOnClickListener {
                currentMenuItem?.let { mi ->
                    val cur = quantities[mi.id] ?: 0
                    quantities[mi.id] = cur + 1
                    binding.tvQty.text = (cur + 1).toString()
                    android.util.Log.d(
                            "MenuAdapter",
                            "Plus clicked for ${mi.name} (ID: ${mi.id}), old qty: $cur, new qty: ${cur + 1}"
                    )
                    onQuantityChanged?.invoke(calculateTotal())
                }
                        ?: run {
                            android.util.Log.e(
                                    "MenuAdapter",
                                    "Plus clicked but currentMenuItem is null!"
                            )
                        }
            }

            binding.btnMinus.setOnClickListener {
                currentMenuItem?.let { mi ->
                    val cur = quantities[mi.id] ?: 0
                    val new = (cur - 1).coerceAtLeast(0)
                    quantities[mi.id] = new
                    binding.tvQty.text = new.toString()
                    android.util.Log.d("MenuAdapter", "Minus clicked for ${mi.name}, new qty: $new")
                    onQuantityChanged?.invoke(calculateTotal())
                }
                        ?: run {
                            android.util.Log.e(
                                    "MenuAdapter",
                                    "Minus clicked but currentMenuItem is null!"
                            )
                        }
            }
        }

        fun bind(mi: MenuItem) {
            currentMenuItem = mi
            binding.tvMenuName.text = mi.name
            binding.tvMenuPrice.text = formatPrice(mi.price)

            // نمایش مقدار فعلی
            val currentQty = quantities[mi.id] ?: 0
            binding.tvQty.text = currentQty.toString()
        }

        private fun formatPrice(price: Long): String {
            return String.format("%,d", price)
        }
    }

    private fun calculateTotal(): Long {
        var total = 0L
        for (mi in items) {
            val q = quantities[mi.id] ?: 0
            val itemTotal = mi.price * q
            total += itemTotal
            if (q > 0) {
                android.util.Log.d(
                        "MenuAdapter",
                        "Item: ${mi.name}, Qty: $q, Price: ${mi.price}, Total: $itemTotal"
                )
            }
        }
        android.util.Log.d("MenuAdapter", "Grand Total: $total")
        return total
    }
}
