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
        return items.mapNotNull { it.copy().let { mi ->
            val q = quantities[mi.id] ?: 0
            if (q > 0) OrderItem(menuId = mi.id, name = mi.name, price = mi.price, quantity = q) else null
        } }
    }

    inner class VH(private val binding: ItemMenuRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mi: MenuItem) {
            binding.tvMenuName.text = mi.name
            binding.tvMenuPrice.text = "${mi.price}"
            val idKey = mi.id
            binding.btnPlus.setOnClickListener {
                val cur = quantities[idKey] ?: 0
                quantities[idKey] = cur + 1
                binding.tvQty.text = (cur + 1).toString()
                onQuantityChanged?.invoke(calculateTotal())
            }
            binding.btnMinus.setOnClickListener {
                val cur = quantities[idKey] ?: 0
                val new = (cur - 1).coerceAtLeast(0)
                quantities[idKey] = new
                binding.tvQty.text = new.toString()
                onQuantityChanged?.invoke(calculateTotal())
            }
        }
    }

    private fun calculateTotal(): Long {
        var total = 0L
        for (mi in items) {
            val q = quantities[mi.id] ?: 0
            total += mi.price * q
        }
        return total
    }
}