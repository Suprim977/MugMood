package com.example.mugmood.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mugmood.model.OrderModel
import com.example.mugmood.repository.OrderRepository

class OrderViewModel(private val repo: OrderRepository) : ViewModel() {

    private val _allOrders = MutableLiveData<List<OrderModel>>(emptyList())
    val allOrders: LiveData<List<OrderModel>> = _allOrders

    private val _userOrders = MutableLiveData<List<OrderModel>>(emptyList())
    val userOrders: LiveData<List<OrderModel>> = _userOrders

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadAllOrders() {
        repo.getAllOrders { list, success, msg ->
            if (success) _allOrders.value = list
            else _error.value = msg
        }
    }

    fun loadOrdersByUser(userId: String) {
        repo.getOrdersByUser(userId) { list, success, msg ->
            if (success) _userOrders.value = list
            else _error.value = msg
        }
    }

    fun placeOrder(order: OrderModel) {
        repo.placeOrder(order) { success, msg ->
            if (!success) _error.value = msg
        }
    }

    fun cancelOrder(orderId: String, callback: (Boolean, String) -> Unit) {
        repo.cancelOrder(orderId) { success, msg ->
            if (!success) _error.value = msg
            callback(success, msg)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
