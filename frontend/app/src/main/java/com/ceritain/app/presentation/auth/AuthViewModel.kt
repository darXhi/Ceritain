package com.ceritain.app.presentation.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.utils.SingleLiveEvent
import com.ceritain.app.data.model.User
import com.ceritain.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableLiveData<NetworkResult<User>?>()
    val loginState: LiveData<NetworkResult<User>?> = _loginState

    private val _registerState = MutableLiveData<NetworkResult<Boolean>?>()
    val registerState: LiveData<NetworkResult<Boolean>?> = _registerState

    val navigationToHome = SingleLiveEvent<Unit>()
    val navigationToLogin = SingleLiveEvent<Unit>()

    fun login(email: String, password: String) {
        if (email.trim().isEmpty()) {
            _loginState.value = NetworkResult.Error("Email tidak boleh kosong")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _loginState.value = NetworkResult.Error("Email tidak valid")
            return
        }
        if (password.trim().isEmpty()) {
            _loginState.value = NetworkResult.Error("Password tidak boleh kosong")
            return
        }

        _loginState.value = NetworkResult.Loading
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _loginState.value = result
            if (result is NetworkResult.Success) {
                navigationToHome.call()
            }
        }
    }

    fun register(
        fullName: String,
        username: String,
        phoneNumber: String,
        password: String,
        confirmPassword: String
    ) {
        val trimmedName = fullName.trim()
        val trimmedUsername = username.trim()
        val trimmedPhone = phoneNumber.trim()

        if (trimmedName.isEmpty()) {
            _registerState.value = NetworkResult.Error("Nama lengkap tidak boleh kosong")
            return
        }
        if (trimmedUsername.length < 3) {
            _registerState.value = NetworkResult.Error("Username minimal 3 karakter")
            return
        }
        if (!trimmedUsername.matches(Regex("^[a-zA-Z0-9_]+$"))) {
            _registerState.value = NetworkResult.Error("Username hanya boleh huruf, angka, dan underscore (_)")
            return
        }
        if (trimmedPhone.length < 10 || !trimmedPhone.all { it.isDigit() }) {
            _registerState.value = NetworkResult.Error("Nomor telepon tidak valid (minimal 10 digit angka)")
            return
        }
        if (password.length < 8) {
            _registerState.value = NetworkResult.Error("Password minimal 8 karakter")
            return
        }
        if (password != confirmPassword) {
            _registerState.value = NetworkResult.Error("Konfirmasi password tidak cocok")
            return
        }

        _registerState.value = NetworkResult.Loading
        viewModelScope.launch {
            val result = authRepository.register(trimmedName, trimmedUsername, trimmedPhone, password)
            _registerState.value = result
            if (result is NetworkResult.Success) {
                navigationToLogin.call()
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = null
    }

    fun resetRegisterState() {
        _registerState.value = null
    }
}
