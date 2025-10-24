package com.example.chikoorder.ui.menu

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.chikoorder.R
import com.example.chikoorder.data.models.MenuItem

class MenuItemDialog(
    private val context: Context,
    private val menuItem: MenuItem? = null,
    private val onSave: (name: String, price: Long) -> Unit
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_menu_item)
        
        // Make dialog wider
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        
        val etName = findViewById<EditText>(R.id.etMenuItemName)
        val etPrice = findViewById<EditText>(R.id.etMenuItemPrice)
        
        // If editing existing item, populate fields
        if (menuItem != null) {
            etName.setText(menuItem.name)
            etPrice.setText(menuItem.price.toString())
        }
        
        // Save button
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveMenuItem)
            .setOnClickListener {
                val name = etName.text.toString().trim()
                val priceText = etPrice.text.toString().trim()
                
                if (name.isEmpty()) {
                    Toast.makeText(context, "لطفاً نام آیتم را وارد کنید", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                if (priceText.isEmpty()) {
                    Toast.makeText(context, "لطفاً قیمت را وارد کنید", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                try {
                    val price = priceText.toLong()
                    if (price <= 0) {
                        Toast.makeText(context, "قیمت باید بیشتر از صفر باشد", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    
                    onSave(name, price)
                    dismiss()
                } catch (e: NumberFormatException) {
                    Toast.makeText(context, "لطفاً قیمت معتبر وارد کنید", Toast.LENGTH_SHORT).show()
                }
            }
        
        // Cancel button
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelMenuItem)
            .setOnClickListener {
                dismiss()
            }
    }
}
