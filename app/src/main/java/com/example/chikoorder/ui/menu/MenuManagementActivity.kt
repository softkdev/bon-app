package com.example.chikoorder.ui.menu

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chikoorder.data.models.MenuItem
import com.example.chikoorder.databinding.ActivityMenuManagementBinding
import com.example.chikoorder.ui.menu.adapter.MenuManagementAdapter
import kotlinx.coroutines.launch

class MenuManagementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuManagementBinding
    private lateinit var adapter: MenuManagementAdapter
    private val menuItems = mutableListOf<MenuItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Add back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "مدیریت منو"

        setupRecyclerView()
        setupClickListeners()
        loadMenuItems()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        // Reload menu items when returning to this activity
        loadMenuItems()
    }

    private fun setupRecyclerView() {
        adapter =
                MenuManagementAdapter(
                        menuItems = menuItems,
                        onEditClick = { menuItem -> showEditDialog(menuItem) },
                        onDeleteClick = { menuItem -> deleteMenuItem(menuItem) }
                )

        binding.rvMenuItems.layoutManager = LinearLayoutManager(this)
        binding.rvMenuItems.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnAddMenuItem.setOnClickListener { showAddDialog() }

        binding.btnSaveMenu.setOnClickListener { saveMenuItems() }

        binding.btnBack.setOnClickListener {
            finish() // Go back to settings
        }
    }

    private fun loadMenuItems() {
        lifecycleScope.launch {
            try {
                // Load saved menu items from SharedPreferences
                val sharedPrefs = getSharedPreferences("menu_items", Context.MODE_PRIVATE)
                val menuData = sharedPrefs.getString("menu_data", null)

                menuItems.clear()

                if (menuData != null && menuData.isNotEmpty()) {
                    // Parse saved menu items
                    val itemStrings = menuData.split("|")
                    itemStrings.forEach { itemString ->
                        val parts = itemString.split(",")
                        if (parts.size == 3) {
                            try {
                                val id = parts[0].toLong()
                                val name = parts[1]
                                val price = parts[2].toLong()
                                menuItems.add(MenuItem(id = id, name = name, price = price))
                            } catch (e: Exception) {
                                // Skip invalid items
                            }
                        }
                    }
                } else {
                    // Only use default items if no saved data exists
                    menuItems.addAll(getDefaultMenuItems())
                }

                adapter.notifyDataSetChanged()
            } catch (e: Exception) {
                Toast.makeText(
                                this@MenuManagementActivity,
                                "خطا در بارگذاری منو",
                                Toast.LENGTH_SHORT
                        )
                        .show()
            }
        }
    }

    private fun getDefaultMenuItems(): List<MenuItem> {
        return listOf(
                MenuItem(id = 1, name = "جوجه", price = 120000),
                MenuItem(id = 2, name = "کباب", price = 150000),
                MenuItem(id = 3, name = "نوشابه", price = 20000)
        )
    }

    private fun showAddDialog() {
        val dialog = MenuItemDialog(this) { name, price -> addMenuItem(name, price) }
        dialog.show()
    }

    private fun showEditDialog(menuItem: MenuItem) {
        val dialog =
                MenuItemDialog(this, menuItem) { name, price ->
                    updateMenuItem(menuItem, name, price)
                }
        dialog.show()
    }

    private fun addMenuItem(name: String, price: Long) {
        val newItem =
                MenuItem(
                        id = if (menuItems.isEmpty()) 1 else (menuItems.maxOf { it.id } + 1),
                        name = name,
                        price = price
                )

        menuItems.add(newItem)
        adapter.notifyItemInserted(menuItems.size - 1)
        Toast.makeText(this, "آیتم جدید اضافه شد", Toast.LENGTH_SHORT).show()
    }

    private fun updateMenuItem(menuItem: MenuItem, name: String, price: Long) {
        val index = menuItems.indexOfFirst { it.id == menuItem.id }
        if (index != -1) {
            menuItems[index] = menuItem.copy(name = name, price = price)
            adapter.notifyItemChanged(index)
            Toast.makeText(this, "آیتم به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteMenuItem(menuItem: MenuItem) {
        val index = menuItems.indexOfFirst { it.id == menuItem.id }
        if (index != -1) {
            menuItems.removeAt(index)
            adapter.notifyItemRemoved(index)
            Toast.makeText(this, "آیتم حذف شد", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveMenuItems() {
        // Save menu items to SharedPreferences for now
        // In a real app, you'd save to database
        val sharedPrefs = getSharedPreferences("menu_items", Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()

        // Convert menu items to JSON or simple format
        val menuJson = menuItems.joinToString("|") { "${it.id},${it.name},${it.price}" }
        editor.putString("menu_data", menuJson)
        editor.apply()

        Toast.makeText(this, "منو ذخیره شد", Toast.LENGTH_SHORT).show()
        finish() // Go back to settings
    }
}
