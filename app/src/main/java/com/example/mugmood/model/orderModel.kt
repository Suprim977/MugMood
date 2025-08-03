package com.example.mugmood.model

data class OrderModel(
    var orderId: String = "",
    val userId: String = "",
    val items: List<CartItemModel> = emptyList(),
    val totalAmount: Double = 0.0,
    val orderStatus: String = "Pending",
    val orderDate: Long = System.currentTimeMillis()
)
