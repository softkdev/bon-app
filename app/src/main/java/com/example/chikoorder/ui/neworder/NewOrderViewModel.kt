package com.example.chikoorder.ui.neworder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chikoorder.data.AppDatabase
import com.example.chikoorder.data.models.MenuItem
import com.example.chikoorder.data.models.Order
import com.example.chikoorder.data.models.OrderItem
import com.example.chikoorder.data.repository.OrderRepository
import com.example.chikoorder.data.sms.RetrofitSmsSender
import kotlinx.coroutines.launch

class NewOrderViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = OrderRepository(db.orderDao())

    // simple in-memory menu (for initial demo)
    val menu = mutableListOf(
        MenuItem(name = "جوجه", price = 120000),
        MenuItem(name = "کباب", price = 150000),
        MenuItem(name = "نوشابه", price = 20000)
    )

    // TODO: replace with DI for real SmsSender implementation
    private val smsSender = RetrofitSmsSender(
        apiUrl = "https://example-sms-provider.com/send", // TODO
        apiKey = "YOUR_API_KEY"
    )

    fun registerOrder(fullName: String, phone: String, items: List<OrderItem>, onComplete: (Boolean, Long?) -> Unit) {
        val total = items.sumOf { it.price * it.quantity }
        val order = Order(
            customerFullName = fullName,
            phoneNumber = phone,
            items = items,
            totalPrice = total
        )
        viewModelScope.launch {
            val id = repository.insertOrder(order)
            // send first SMS
            val msg = "سلام ${order.customerFullName} — سفارش شما با شماره فیش #${id} ثبت شد. مجموع: ${order.totalPrice} تومان."
            val sent = smsSender.sendSms(order.phoneNumber, msg)
            onComplete(sent, id)
        }
    }
}