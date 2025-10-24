package com.example.chikoorder.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chikoorder.data.AppDatabase
import com.example.chikoorder.data.repository.OrderRepository
import java.util.*
import kotlinx.coroutines.launch

data class DetailedSalesReport(
        val totalSales: Long,
        val totalOrders: Int,
        val itemBreakdown: List<ItemSalesSummary>
)

data class ItemSalesSummary(
        val itemName: String,
        val totalQuantity: Int,
        val totalRevenue: Long,
        val averagePrice: Long
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = OrderRepository(db.orderDao())

    fun getDailySales(onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endOfDay = calendar.timeInMillis

            val total = repository.getSalesSumForDay(startOfDay, endOfDay)
            onComplete(total)
        }
    }

    fun getDetailedDailySales(onComplete: (DetailedSalesReport) -> Unit) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endOfDay = calendar.timeInMillis

            val orders = repository.getOrdersForDay(startOfDay, endOfDay)

            // Calculate total sales and order count
            val totalSales = orders.sumOf { it.totalPrice }
            val totalOrders = orders.size

            // Calculate item breakdown
            val itemMap = mutableMapOf<String, ItemSalesSummary>()

            orders.forEach { order ->
                order.items.forEach { item ->
                    val existing = itemMap[item.name]
                    if (existing != null) {
                        itemMap[item.name] =
                                existing.copy(
                                        totalQuantity = existing.totalQuantity + item.quantity,
                                        totalRevenue =
                                                existing.totalRevenue + (item.price * item.quantity)
                                )
                    } else {
                        itemMap[item.name] =
                                ItemSalesSummary(
                                        itemName = item.name,
                                        totalQuantity = item.quantity,
                                        totalRevenue = item.price * item.quantity,
                                        averagePrice = item.price
                                )
                    }
                }
            }

            // Calculate average prices
            val itemBreakdown =
                    itemMap.values
                            .map { item ->
                                item.copy(
                                        averagePrice =
                                                if (item.totalQuantity > 0)
                                                        item.totalRevenue / item.totalQuantity
                                                else 0L
                                )
                            }
                            .sortedByDescending { it.totalRevenue }

            val report =
                    DetailedSalesReport(
                            totalSales = totalSales,
                            totalOrders = totalOrders,
                            itemBreakdown = itemBreakdown
                    )

            onComplete(report)
        }
    }
}
