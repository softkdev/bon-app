package com.example.chikoorder.data.models

data class OrderItem(
    val menuId: Long,
    val name: String,
    val price: Long,
    val quantity: Int
)