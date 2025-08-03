package com.example.mugmood.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mugmood.model.AddressModel
import com.example.mugmood.repository.AddressRepository

class AddressViewModel(private val repo: AddressRepository) : ViewModel() {

    private val _addresses = MutableLiveData<List<AddressModel>>(emptyList())
    val addresses: LiveData<List<AddressModel>> = _addresses

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun addAddress(address: AddressModel, callback: (Boolean, String) -> Unit) {
        repo.addAddress(address) { success, msg ->
            if (success) loadAddresses(address.userId)
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun getAddresses(userId: String, callback: (List<AddressModel>) -> Unit) {
        repo.getAddresses(userId) { list ->
            _addresses.value = list
            callback(list)
        }
    }

    fun updateAddress(address: AddressModel, callback: (Boolean, String) -> Unit) {
        repo.updateAddress(address) { success, msg ->
            if (success) loadAddresses(address.userId)
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun deleteAddress(addressId: String, userId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAddress(addressId) { success, msg ->
            if (success) loadAddresses(userId)
            else _error.value = msg
            callback(success, msg)
        }
    }

    fun loadAddresses(userId: String) {
        getAddresses(userId) { /* updated via LiveData */ }
    }
}
