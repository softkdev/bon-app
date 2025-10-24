package com.example.chikoorder.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
        @PrimaryKey(autoGenerate = true) val id: Long = 0, // receipt number
        val customerFullName: String,
        val phoneNumber: String,
        val items: List<OrderItem>,
        val totalPrice: Long,
        var status: String = "preparing",
        val description: String = "",
        val createdAt: Long = System.currentTimeMillis(),
        var updatedAt: Long = System.currentTimeMillis()
)
