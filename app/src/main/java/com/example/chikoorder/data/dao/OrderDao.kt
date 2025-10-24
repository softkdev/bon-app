package com.example.chikoorder.data.dao

import androidx.room.*
import com.example.chikoorder.data.models.Order

@Dao
interface OrderDao {
    @Insert
    suspend fun insert(order: Order): Long

    @Update
    suspend fun update(order: Order)

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    suspend fun getAllOrders(): List<Order>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Long): Order?

    @Query("SELECT SUM(totalPrice) FROM orders WHERE createdAt BETWEEN :startOfDay AND :endOfDay")
    suspend fun getSalesSumForDay(startOfDay: Long, endOfDay: Long): Long?

    @Query("SELECT * FROM orders WHERE createdAt BETWEEN :startOfDay AND :endOfDay ORDER BY createdAt DESC")
    suspend fun getOrdersForDay(startOfDay: Long, endOfDay: Long): List<Order>
}