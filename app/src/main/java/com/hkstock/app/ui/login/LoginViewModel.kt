package com.hkstock.app.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hkstock.app.HKStockApp
import com.hkstock.app.auth.AuthManager
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository = (application as HKStockApp).userRepository
    private val authManager = AuthManager(application)

    private val _loginResult = MutableLiveData<Result<Long>>()
    val loginResult: LiveData<Result<Long>> = _loginResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginResult.value = Result.failure(IllegalArgumentException("Please fill in all fields"))
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = userRepository.login(email, password)
            result.onSuccess { user ->
                authManager.saveUserSession(user)
                _loginResult.value = Result.success(user.id)
            }
            result.onFailure {
                _loginResult.value = Result.failure(it)
            }
            _isLoading.value = false
        }
    }

    fun isLoggedIn(): Boolean = authManager.isLoggedIn()
}
