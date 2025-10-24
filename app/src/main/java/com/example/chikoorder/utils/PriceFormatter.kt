package com.example.chikoorder.utils

object PriceFormatter {
    fun format(price: Long): String {
        return String.format("%,d", price)
    }
    
    fun formatWithCurrency(price: Long): String {
        return "${format(price)} تومان"
    }
}
