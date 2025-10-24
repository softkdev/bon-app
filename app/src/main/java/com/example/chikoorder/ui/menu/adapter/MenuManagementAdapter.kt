package com.example.chikoorder.ui.menu.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chikoorder.R
import com.example.chikoorder.data.models.MenuItem
import com.example.chikoorder.utils.PriceFormatter

class MenuManagementAdapter(
    private val menuItems: MutableList<MenuItem>,
    private val onEditClick: (MenuItem) -> Unit,
    private val onDeleteClick: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuManagementAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvMenuItemName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvMenuItemPrice)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditMenuItem)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteMenuItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu_management, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val menuItem = menuItems[position]
        
        holder.tvName.text = menuItem.name
        holder.tvPrice.text = PriceFormatter.formatWithCurrency(menuItem.price)
        
        holder.btnEdit.setOnClickListener {
            onEditClick(menuItem)
        }
        
        holder.btnDelete.setOnClickListener {
            onDeleteClick(menuItem)
        }
    }

    override fun getItemCount(): Int = menuItems.size
}
