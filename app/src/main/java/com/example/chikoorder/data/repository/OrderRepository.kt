package com.example.chikoorder.data.repository

import com.example.chikoorder.data.dao.OrderDao
import com.example.chikoorder.data.models.Order

class OrderRepository(private val orderDao: OrderDao) {
    suspend fun insertOrder(order: Order): Long = orderDao.insert(order)
    suspend fun updateOrder(order: Order) = orderDao.update(order)
    suspend fun getAllOrders(): List<Order> = orderDao.getAllOrders()
    suspend fun getOrderById(id: Long) = orderDao.getOrderById(id)
    suspend fun getSalesSumForDay(start: Long, end: Long) =
            orderDao.getSalesSumForDay(start, end) ?: 0L
    suspend fun getOrdersForDay(start: Long, end: Long) = orderDao.getOrdersForDay(start, end)
}
