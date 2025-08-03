package com.example.mugmood.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mugmood.model.CartItemModel
import com.example.mugmood.repository.CartRepository

class CartViewModel(private val repo: CartRepository) : ViewModel() {

    private val _cartItems = MutableLiveData<List<CartItemModel>>(emptyList())
    val cartItems: LiveData<List<CartItemModel>> = _cartItems

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadCartItems() {
        repo.getCartItems { items, success, msg ->
            if (success) {
                _cartItems.value = items
            } else {
                _error.value = msg
            }
        }
    }

    fun addToCart(item: CartItemModel) {
        repo.addToCart(item) { success, msg ->
            if (success) loadCartItems()
            else _error.value = msg
        }
    }

    fun updateQuantity(cartItemId: String, newQty: Int) {
        repo.updateCartItemQuantity(cartItemId, newQty) { success, msg ->
            if (success) loadCartItems()
            else _error.value = msg
        }
    }

    fun removeCartItem(cartItemId: String) {
        repo.removeCartItem(cartItemId) { success, msg ->
            if (success) loadCartItems()
            else _error.value = msg
        }
    }

    fun clearError() {
        _error.value = null
    }
}
