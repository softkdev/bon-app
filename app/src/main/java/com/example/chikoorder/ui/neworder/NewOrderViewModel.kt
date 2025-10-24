package com.example.chikoorder.ui.neworder

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chikoorder.data.AppDatabase
import com.example.chikoorder.data.models.MenuItem
import com.example.chikoorder.data.models.Order
import com.example.chikoorder.data.models.OrderItem
import com.example.chikoorder.data.repository.OrderRepository
import com.example.chikoorder.data.sms.RetrofitSmsSender
import com.example.chikoorder.utils.SimpleSmsSender
import com.example.chikoorder.utils.PriceFormatter
import kotlinx.coroutines.launch

class NewOrderViewModel(application: Application) : AndroidViewModel(application) {
        private val db = AppDatabase.getInstance(application)
        private val repository = OrderRepository(db.orderDao())

        // Function to get current menu items (loads fresh data each time)
        fun getMenu(): MutableList<MenuItem> {
                return loadMenuItems()
        }

        // TODO: replace with DI for real SmsSender implementation
        private val smsSender =
                RetrofitSmsSender(
                        apiUrl = "https://example-sms-provider.com/send", // TODO
                        apiKey = "YOUR_API_KEY"
                )

        fun registerOrder(
                fullName: String,
                phone: String,
                items: List<OrderItem>,
                description: String,
                onComplete: (Boolean, Long?) -> Unit
        ) {
                android.util.Log.d(
                        "NewOrderViewModel",
                        "registerOrder called: name=$fullName, phone=$phone, items=${items.size}"
                )
                val total = items.sumOf { it.price * it.quantity }
                val order =
                        Order(
                                customerFullName = fullName,
                                phoneNumber = phone,
                                items = items,
                                totalPrice = total,
                                description = description
                        )
                viewModelScope.launch {
                        val id = repository.insertOrder(order)
                        android.util.Log.d("NewOrderViewModel", "Order inserted with ID: $id")
                        // Update order with the generated ID
                        val orderWithId = order.copy(id = id)

                        // Send SMS using SimpleSmsSender
                        android.util.Log.d("NewOrderViewModel", "=== ORDER CONFIRMATION SMS ===")
                        android.util.Log.d(
                                "NewOrderViewModel",
                                "Order ID: ${orderWithId.id}, Customer: ${orderWithId.customerFullName}, Phone: ${orderWithId.phoneNumber}"
                        )
                        val message =
                                "${orderWithId.customerFullName} سفارش شما به شماره ${orderWithId.id} ثبت شد!\nمجموع: ${PriceFormatter.formatWithCurrency(orderWithId.totalPrice)}"
                        android.util.Log.d("NewOrderViewModel", "SMS Message: $message")
                        SimpleSmsSender.sendSms(orderWithId.phoneNumber, message)
                        android.util.Log.d("NewOrderViewModel", "SMS sent via SimpleSmsSender ✅")
                        onComplete(true, id)
                }
        }

        private fun loadMenuItems(): MutableList<MenuItem> {
                val sharedPrefs =
                        getApplication<Application>()
                                .getSharedPreferences("menu_items", Context.MODE_PRIVATE)
                val menuData = sharedPrefs.getString("menu_data", null)

                return if (menuData != null && menuData.isNotEmpty()) {
                        // Parse saved menu items
                        val items = mutableListOf<MenuItem>()
                        val itemStrings = menuData.split("|")
                        itemStrings.forEach { itemString ->
                                val parts = itemString.split(",")
                                if (parts.size == 3) {
                                        try {
                                                val id = parts[0].toLong()
                                                val name = parts[1]
                                                val price = parts[2].toLong()
                                                items.add(
                                                        MenuItem(
                                                                id = id,
                                                                name = name,
                                                                price = price
                                                        )
                                                )
                                        } catch (e: Exception) {
                                                // Skip invalid items
                                        }
                                }
                        }
                        items
                } else {
                        // Return default menu if no saved data
                        mutableListOf(
                                MenuItem(id = 1, name = "جوجه", price = 120000),
                                MenuItem(id = 2, name = "کباب", price = 150000),
                                MenuItem(id = 3, name = "نوشابه", price = 20000)
                        )
                }
        }
}
