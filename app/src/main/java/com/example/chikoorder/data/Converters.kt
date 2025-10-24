package com.example.chikoorder.data

import androidx.room.TypeConverter
import com.example.chikoorder.data.models.OrderItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromOrderItemList(value: List<OrderItem>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toOrderItemList(value: String?): List<OrderItem>? {
        if (value == null) return emptyList()
        val listType = object : TypeToken<List<OrderItem>>() {}.type
        return gson.fromJson(value, listType)
    }
}