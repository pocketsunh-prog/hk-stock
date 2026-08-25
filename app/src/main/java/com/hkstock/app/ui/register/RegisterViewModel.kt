package com.hkstock.app.ui.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hkstock.app.HKStockApp
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository = (application as HKStockApp).userRepository

    private val _registerResult = MutableLiveData<Result<Long>>()
    val registerResult: LiveData<Result<Long>> = _registerResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _registerResult.value = Result.failure(IllegalArgumentException("Please fill in all fields"))
            return
        }
        if (password != confirmPassword) {
            _registerResult.value = Result.failure(IllegalArgumentException("Passwords do not match"))
            return
        }
        if (password.length < 6) {
            _registerResult.value = Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = userRepository.register(email, password, name)
            result.onSuccess {
                _registerResult.value = Result.success(it.id)
            }
            result.onFailure {
                _registerResult.value = Result.failure(it)
            }
            _isLoading.value = false
        }
    }
}
