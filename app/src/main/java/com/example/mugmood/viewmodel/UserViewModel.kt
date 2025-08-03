package com.example.mugmood.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mugmood.model.UserModel
import com.example.mugmood.repository.UserRepository

class UserViewModel(private val repo: UserRepository) : ViewModel() {

    private val _user = MutableLiveData<UserModel?>()
    val users: LiveData<UserModel?> = _user

    private val _userEmail = MutableLiveData<String>()
    val userEmail: LiveData<String> = _userEmail

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        repo.login(email, password) { success, message ->
            if (success) _userEmail.value = email
            else _error.value = message
            callback(success, message)
        }
    }

    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        repo.register(email, password) { success, message, uid ->
            callback(success, message, uid)
        }
    }

    fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        repo.addUserToDatabase(userId, model) { success, msg ->
            if (success) _user.value = model
            callback(success, msg)
        }
    }

    fun getUserById(userId: String) {
        repo.getUserById(userId) { model, ok, msg ->
            if (ok && model != null) _user.value = model
            else _error.value = msg
        }
    }

    fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        repo.forgetPassword(email) { success, msg ->
            callback(success, msg)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        repo.logout { success, msg ->
            callback(success, msg)
        }
    }

    fun updateProfile(userId: String, data: MutableMap<String, Any?>, callback: (Boolean, String) -> Unit) {
        repo.updateProfile(userId, data) { success, msg ->
            if (success) getUserById(userId)
            callback(success, msg)
        }
    }

    fun getCurrentUser() = repo.getCurrentUser()
}
