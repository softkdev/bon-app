package com.example.chikoorder.ui.orders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chikoorder.data.AppDatabase
import com.example.chikoorder.data.repository.OrderRepository
import com.example.chikoorder.data.sms.RetrofitSmsSender
import kotlinx.coroutines.launch

class OrdersViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repo = OrderRepository(db.orderDao())
    private val smsSender =
            RetrofitSmsSender(
                    apiUrl = "https://example-sms-provider.com/send",
                    apiKey = "YOUR_API_KEY"
            )

    suspend fun getAllOrders() = repo.getAllOrders()

    fun markReady(orderId: Long, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val order =
                    repo.getOrderById(orderId)
                            ?: run {
                                onComplete(false)
                                return@launch
                            }
            order.status = "ready"
            order.updatedAt = System.currentTimeMillis()
            repo.updateOrder(order)
            val msg =
                    "سلام ${order.customerFullName} — غذای شما با شماره فیش #${order.id} آماده شده. لطفا برای تحویل مراجعه کنید."
            val sent = smsSender.sendSms(order.phoneNumber, msg)
            onComplete(sent)
        }
    }
}
